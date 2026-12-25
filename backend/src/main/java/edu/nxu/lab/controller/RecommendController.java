package edu.nxu.lab.controller;

import edu.nxu.lab.common.Result;
import edu.nxu.lab.dto.RecommendResponse;
import edu.nxu.lab.service.RecommendService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    private final RecommendService recommendService;

    public RecommendController(RecommendService recommendService) {
        this.recommendService = recommendService;
    }

    // F17：按年级推荐实验。大模型不可用时 Service 内部降级为本地规则，接口仍返回 code 0
    @GetMapping
    public Result<RecommendResponse> recommend(@RequestAttribute("currentUserId") Long currentUserId,
                                               @RequestParam(required = false) String grade) {
        return Result.ok(recommendService.recommend(currentUserId, grade));
    }
}
