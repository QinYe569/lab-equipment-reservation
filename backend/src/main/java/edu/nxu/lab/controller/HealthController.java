package edu.nxu.lab.controller;

import edu.nxu.lab.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    // 路径故意放在 /api 之外，这样你后面加鉴权拦截器时不用再放行它。
    // 第 1 天的硬门槛「App 成功请求到自己电脑上的 Spring Boot」就用这个接口验。
    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }
}
