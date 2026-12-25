package edu.nxu.lab.service;

import edu.nxu.lab.common.BusinessException;
import edu.nxu.lab.dto.RecommendResponse;
import edu.nxu.lab.entity.Equipment;
import edu.nxu.lab.repository.EquipmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * F17 实验推荐。
 * 设计取舍：推荐结果不落库（不新增表），只按「用户 + 年级」在内存缓存 10 分钟；
 * 大模型超时或返回异常时用本地规则兜底，保证接口始终返回 code 0。
 */
@Service
public class RecommendService {

    private static final Logger log = LoggerFactory.getLogger(RecommendService.class);

    private static final List<String> GRADES = List.of("大一", "大二", "大三", "大四");
    private static final int MAX_ITEMS = 5;

    private static final String SYSTEM_PROMPT = "你是高校实验室的实验指导教师。"
            + "只输出一个 JSON 数组，不要输出解释文字，不要加代码块标记。"
            + "数组每个元素形如 {\"name\":\"实验或设备名称\",\"reason\":\"不超过30字的推荐理由\",\"difficulty\":\"入门\"}，"
            + "difficulty 只能取 入门、进阶、综合 三者之一。";

    private final EquipmentRepository equipmentRepository;
    private final ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    // key = userId|grade，value 里带过期时间，不落库也不做持久化
    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

    @Value("${llm.base-url:}")
    private String baseUrl;

    @Value("${llm.api-key:}")
    private String apiKey;

    @Value("${llm.model:}")
    private String model;

    @Value("${llm.timeout-seconds:10}")
    private long timeoutSeconds;

    @Value("${llm.cache-minutes:10}")
    private long cacheMinutes;

    public RecommendService(EquipmentRepository equipmentRepository, ObjectMapper objectMapper) {
        this.equipmentRepository = equipmentRepository;
        this.objectMapper = objectMapper;
    }

    public RecommendResponse recommend(Long userId, String grade) {
        String normalized = normalizeGrade(grade);
        String cacheKey = userId + "|" + normalized;
        CacheEntry cached = cache.get(cacheKey);
        if (cached != null && cached.expireAt() > System.currentTimeMillis()) {
            return cached.response();
        }

        List<String> available = availableNames();
        RecommendResponse response;
        try {
            response = new RecommendResponse(normalized, "AI",
                    callModel(normalized, available), tipOf(normalized));
        } catch (Exception e) {
            // 超时、HTTP 报错、返回内容不是合法 JSON 都走这里，页面不会白屏
            log.warn("大模型推荐失败，降级为本地规则：{}", e.toString());
            response = new RecommendResponse(normalized, "RULE",
                    ruleItems(normalized, available), tipOf(normalized));
        }

        if (cache.size() > 200) {
            cache.clear();
        }
        cache.put(cacheKey, new CacheEntry(response,
                System.currentTimeMillis() + cacheMinutes * 60_000L));
        return response;
    }

    // 调用 OpenAI 兼容的 /chat/completions，用 JDK 自带 HttpClient 控制 10 秒超时
    private List<RecommendResponse.Item> callModel(String grade, List<String> available) throws Exception {
        if (baseUrl == null || baseUrl.isBlank() || model == null || model.isBlank()) {
            throw new IllegalStateException("未配置 llm.base-url 或 llm.model");
        }

        Map<String, Object> systemMessage = new LinkedHashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", SYSTEM_PROMPT);

        Map<String, Object> userMessage = new LinkedHashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", "年级：" + grade
                + "\n当前可预约设备：" + String.join("、", available)
                + "\n请推荐 3 个适合" + grade + "学生做的实验，优先使用上面列出的设备。");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model);
        payload.put("temperature", 0.4);
        payload.put("messages", List.of(systemMessage, userMessage));

        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl))
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(
                        objectMapper.writeValueAsString(payload), StandardCharsets.UTF_8));
        if (apiKey != null && !apiKey.isBlank()) {
            builder.header("Authorization", "Bearer " + apiKey);
        }

        HttpResponse<String> httpResponse = httpClient.send(builder.build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (httpResponse.statusCode() / 100 != 2) {
            throw new IllegalStateException("大模型返回 HTTP " + httpResponse.statusCode());
        }
        return parseItems(httpResponse.body());
    }

    // 从 choices[0].message.content 里取出模型输出的 JSON 数组
    private List<RecommendResponse.Item> parseItems(String body) {
        JsonNode root = objectMapper.readTree(body);
        JsonNode contentNode = root.path("choices").path(0).path("message").path("content");
        String content = stripFence(contentNode.isString() ? contentNode.asString() : contentNode.toString());

        JsonNode array = objectMapper.readTree(content);
        if (!array.isArray()) {
            array = array.path("items");
        }
        if (!array.isArray()) {
            throw new IllegalStateException("大模型返回内容不是 JSON 数组");
        }

        List<RecommendResponse.Item> items = new ArrayList<>();
        for (JsonNode node : array) {
            String name = text(node, "name");
            if (name.isBlank()) {
                continue;
            }
            items.add(new RecommendResponse.Item(name,
                    text(node, "reason"),
                    normalizeDifficulty(text(node, "difficulty"))));
            if (items.size() >= MAX_ITEMS) {
                break;
            }
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("大模型返回的推荐为空");
        }
        return items;
    }

    // 模型有时会把 JSON 包在 ```json 里，这里去掉首尾的代码块标记
    private String stripFence(String content) {
        String text = content == null ? "" : content.trim();
        if (text.startsWith("```")) {
            int firstLineEnd = text.indexOf('\n');
            if (firstLineEnd > 0) {
                text = text.substring(firstLineEnd + 1);
            }
            int fence = text.lastIndexOf("```");
            if (fence >= 0) {
                text = text.substring(0, fence);
            }
        }
        return text.trim();
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return "";
        }
        String raw = value.isString() ? value.asString() : value.toString();
        return raw.replace("\"", "").trim();
    }

    private String normalizeDifficulty(String difficulty) {
        if ("进阶".equals(difficulty) || "综合".equals(difficulty)) {
            return difficulty;
        }
        return "入门";
    }

    // 本地规则兜底：年级 → 设备类别关键词，命中在架设备就用真实设备名
    private List<RecommendResponse.Item> ruleItems(String grade, List<String> available) {
        String[] keywords = ruleKeywords(grade);
        String difficulty = "大四".equals(grade) ? "综合" : ("大三".equals(grade) ? "进阶" : "入门");
        List<RecommendResponse.Item> items = new ArrayList<>();

        for (String keyword : keywords) {
            for (String name : available) {
                if (name.contains(keyword) && !containsName(items, name)) {
                    items.add(new RecommendResponse.Item(name, ruleReason(grade, keyword), difficulty));
                    break;
                }
            }
            if (items.size() >= 3) {
                break;
            }
        }

        // 命中的在架设备不足两条时，用其它类别的文字实验补齐，避免只推一条或两条重复
        for (String keyword : keywords) {
            if (items.size() >= 2) {
                break;
            }
            if (keywordUsed(items, keyword)) {
                continue;
            }
            String placeholder = keyword + "基础实验";
            if (!containsName(items, placeholder)) {
                items.add(new RecommendResponse.Item(placeholder,
                        ruleReason(grade, keyword), difficulty));
            }
        }
        return items;
    }

    // 已经推荐过「示波器 DS1102」时，不要再补一条「示波器基础实验」
    private boolean keywordUsed(List<RecommendResponse.Item> items, String keyword) {
        for (RecommendResponse.Item item : items) {
            if (item.getName().contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private String[] ruleKeywords(String grade) {
        switch (grade) {
            case "大一":
                return new String[]{"示波器", "万用表", "信号发生器", "直流电源"};
            case "大二":
                return new String[]{"单片机", "开发板", "逻辑分析仪", "数字电路"};
            case "大三":
                return new String[]{"嵌入式", "机械臂", "Kinect", "传感器", "FPGA"};
            default:
                return new String[]{"GPU", "工作站", "服务器", "频谱分析仪"};
        }
    }

    private String ruleReason(String grade, String keyword) {
        return grade + "阶段围绕" + keyword + "熟悉基本操作，再过渡到综合项目";
    }

    private boolean containsName(List<RecommendResponse.Item> items, String name) {
        for (RecommendResponse.Item item : items) {
            if (item.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    private String tipOf(String grade) {
        switch (grade) {
            case "大一":
                return "大一只需完成基础仪器类实验，单次预约建议控制在 2 小时以内";
            case "大二":
                return "大二重点在单片机与数字电路，建议先做完课内实验再预约调试";
            case "大三":
                return "大三可尝试嵌入式与传感器综合实验，预约时长可放宽到 4 小时";
            default:
                return "大四以综合设计与毕业课题为主，建议提前一周预约并写清用途";
        }
    }

    private String normalizeGrade(String grade) {
        String value = grade == null ? "" : grade.trim();
        if (!GRADES.contains(value)) {
            throw new BusinessException(400, "grade 只能是 大一 / 大二 / 大三 / 大四");
        }
        return value;
    }

    // 复用设备条件查询取在架设备，不新增 Repository 方法，ER 图与 SQL 都不用动
    private List<String> availableNames() {
        return equipmentRepository.search(null, null, "AVAILABLE", PageRequest.of(0, 20))
                .getContent()
                .stream()
                .map(Equipment::getName)
                .toList();
    }

    private record CacheEntry(RecommendResponse response, long expireAt) {
    }
}
