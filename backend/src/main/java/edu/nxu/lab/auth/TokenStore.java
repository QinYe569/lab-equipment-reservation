package edu.nxu.lab.auth;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 全班统一约定：token 存后端内存 Map，不碰 HttpSession，也不建 token 表。
 * 代价是后端重启后 token 失效，需要重新登录。
 */
@Component
public class TokenStore {

    // token -> userId
    private final Map<String, Long> tokens = new ConcurrentHashMap<>();

    public String put(Long userId) {
        String token = UUID.randomUUID().toString();
        tokens.put(token, userId);
        return token;
    }

    public Long get(String token) {
        return tokens.get(token);
    }

    public void remove(String token) {
        tokens.remove(token);
    }
}
