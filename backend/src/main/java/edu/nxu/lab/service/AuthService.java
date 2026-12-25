package edu.nxu.lab.service;

import edu.nxu.lab.auth.TokenStore;
import edu.nxu.lab.common.BusinessException;
import edu.nxu.lab.dto.LoginRequest;
import edu.nxu.lab.entity.User;
import edu.nxu.lab.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final TokenStore tokenStore;

    public AuthService(UserRepository userRepository, TokenStore tokenStore) {
        this.userRepository = userRepository;
        this.tokenStore = tokenStore;
    }

    public Map<String, Object> login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException(401, "用户名或密码错误"));
        // 教学简化：明文比较。生产环境必须用 BCrypt 哈希
        if (!user.getPassword().equals(request.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        String token = tokenStore.put(user.getId());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("nickname", user.getNickname());
        data.put("role", user.getRole());
        return data;
    }

    public void logout(String token) {
        if (token != null) {
            tokenStore.remove(token);
        }
    }
}
