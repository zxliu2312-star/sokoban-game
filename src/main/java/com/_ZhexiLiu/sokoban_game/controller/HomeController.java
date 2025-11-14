package com._ZhexiLiu.sokoban_game.controller;

import com._ZhexiLiu.sokoban_game.entity.User;
import com._ZhexiLiu.sokoban_game.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    @Autowired
    private UserService userService;

    // 首页（判断是否登录）
    @GetMapping("/")
    public String home(HttpSession session) {
        Object user = session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        return "redirect:/levels";
    }

    // 登录页
    @GetMapping("/login")
    public String loginPage() {
        return "login"; // login.html
    }

    // 登录表单提交处理
    @PostMapping("/login")
    public String loginSubmit(@RequestParam String username, HttpSession session, Model model) {
        if (username == null || username.trim().length() < 2) {
            model.addAttribute("error", "用户名至少需要2个字符");
            return "login";
        }

        // 使用 UserService 创建或获取用户
        User user = userService.quickLogin(username.trim());
        session.setAttribute("user", user);

        return "redirect:/levels";
    }

    // 关卡选择页
    @GetMapping("/levels")
    public String levelsPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "levels"; // levels.html
    }

    // 游戏页
    @GetMapping("/game")
    public String gamePage(@RequestParam(required = false) Integer level, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        model.addAttribute("level", level != null ? level : 1);
        return "game"; // game.html
    }

    // 排行榜页
    @GetMapping("/leaderboard")
    public String leaderboardPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "leaderboard"; // leaderboard.html
    }

    // 登出
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
