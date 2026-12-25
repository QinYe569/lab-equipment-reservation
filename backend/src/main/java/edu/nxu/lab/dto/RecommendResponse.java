package edu.nxu.lab.dto;

import java.util.List;

/**
 * F17 实验推荐的响应体。
 * source 为 AI 表示大模型生成，RULE 表示大模型不可用时的本地规则兜底。
 */
public class RecommendResponse {

    private String grade;
    private String source;
    private List<Item> items;
    private String tip;

    public RecommendResponse() {
    }

    public RecommendResponse(String grade, String source, List<Item> items, String tip) {
        this.grade = grade;
        this.source = source;
        this.items = items;
        this.tip = tip;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public String getTip() {
        return tip;
    }

    public void setTip(String tip) {
        this.tip = tip;
    }

    /** 单条推荐：实验/设备名称、推荐理由、难度 */
    public static class Item {

        private String name;
        private String reason;
        private String difficulty;

        public Item() {
        }

        public Item(String name, String reason, String difficulty) {
            this.name = name;
            this.reason = reason;
            this.difficulty = difficulty;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        public String getDifficulty() {
            return difficulty;
        }

        public void setDifficulty(String difficulty) {
            this.difficulty = difficulty;
        }
    }
}
