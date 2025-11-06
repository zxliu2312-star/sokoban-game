package com._ZhexiLiu.sokoban_game.controller;

import com._ZhexiLiu.sokoban_game.entity.User;
import com._ZhexiLiu.sokoban_game.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class ApiController {

    @Autowired
    private UserService userService;

    @GetMapping("/check-auth")
    public ResponseEntity<?> checkAuth(HttpSession session) {
        User user = (User) session.getAttribute("user");
        Map<String, Object> response = new HashMap<>();

        if (user != null) {
            response.put("success", true);
            response.put("user", user);
        } else {
            response.put("success", false);
            response.put("message", "未登录");
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping("/quick-login")
    public ResponseEntity<?> quickLogin(@RequestBody Map<String, String> loginData, HttpSession session) {
        String username = loginData.get("username");

        try {
            User user = userService.quickLogin(username);
            session.setAttribute("user", user);
            boolean isNewUser = user.getCreatedAt().isEqual(user.getLastLoginAt());
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("user", userInfo);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "已退出登录");
        return ResponseEntity.ok(response);
    }
}