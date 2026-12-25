package edu.nxu.lab.controller;

import edu.nxu.lab.common.Result;
import edu.nxu.lab.dto.LoginRequest;
import edu.nxu.lab.entity.User;
import edu.nxu.lab.service.AuthService;
import edu.nxu.lab.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    // 登录：这个接口在拦截器里被放行
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.login(request));
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            authService.logout(authorization.substring(7));
        }
        return Result.ok();
    }

    // 当前登录用户信息，App「我的」页用
    @GetMapping("/me")
    public Result<User> me(@RequestAttribute("currentUserId") Long currentUserId) {
        return Result.ok(userService.getRequired(currentUserId));
    }

    // 上传头像后把相对路径写回用户表
    @PutMapping("/avatar")
    public Result<User> updateAvatar(@RequestAttribute("currentUserId") Long currentUserId,
                                     @RequestBody Map<String, String> body) {
        userService.updateAvatar(currentUserId, body.get("avatar"));
        return Result.ok(userService.getRequired(currentUserId));
    }
}
