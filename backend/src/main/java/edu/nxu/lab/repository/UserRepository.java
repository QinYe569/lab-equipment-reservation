package edu.nxu.lab.repository;

import edu.nxu.lab.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // 登录时按用户名查用户
    Optional<User> findByUsername(String username);

    // 判断用户名是否已存在
    boolean existsByUsername(String username);
}
