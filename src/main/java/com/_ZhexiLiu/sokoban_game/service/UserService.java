package com._ZhexiLiu.sokoban_game.service;

import com._ZhexiLiu.sokoban_game.entity.User;
import com._ZhexiLiu.sokoban_game.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    /**
     * 一键登录/注册
     * 如果用户存在则直接登录，不存在则自动创建
     */
    public User quickLogin(String username) {
        System.out.println("=== quickLogin 开始 ===");
        System.out.println("输入的用户名: " + username);

        // 验证用户名
        if (username == null || username.trim().isEmpty()) {
            throw new RuntimeException("用户名不能为空");
        }

        String cleanUsername = username.trim();
        System.out.println("清理后的用户名: " + cleanUsername);

        // 检查用户是否存在
        Optional<User> existingUser = userRepository.findByUsername(cleanUsername);
        System.out.println("用户是否存在: " + existingUser.isPresent());

        if (existingUser.isPresent()) {
            // 用户存在，更新最后登录时间
            User user = existingUser.get();
            System.out.println("找到已存在用户: " + user.getId() + " - " + user.getUsername());
            user.updateLastLogin();
            User savedUser = userRepository.save(user);
            System.out.println("更新用户最后登录时间完成");
            return savedUser;
        } else {
            // 用户不存在，创建新用户
            System.out.println("创建新用户...");
            User newUser = new User(cleanUsername);
            System.out.println("新用户对象: " + newUser);

            try {
                User savedUser = userRepository.save(newUser);
                System.out.println("用户保存成功，ID: " + savedUser.getId());
                return savedUser;
            } catch (Exception e) {
                System.out.println("保存用户时出错: " + e.getMessage());
                e.printStackTrace();
                throw e;
            }
        }
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username.trim());
    }

    public User findById(Long userId) {
        return userRepository.findById(userId).orElse(null);
    }
}