package edu.nxu.lab.service;

import edu.nxu.lab.common.BusinessException;
import edu.nxu.lab.entity.User;
import edu.nxu.lab.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getRequired(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
    }

    // 本项目不引入 Spring Security，管理员校验在 Service 里手写
    public void requireAdmin(Long userId) {
        if (!"ADMIN".equals(getRequired(userId).getRole())) {
            throw new BusinessException(403, "无权限，仅管理员可操作");
        }
    }

    public void updateAvatar(Long userId, String avatarPath) {
        User user = getRequired(userId);
        user.setAvatar(avatarPath);
        userRepository.save(user);
    }
}
