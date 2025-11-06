package com._ZhexiLiu.sokoban_game.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.CrossOrigin;

import jakarta.servlet.http.HttpSession;

@Controller
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class HomeController {

    @GetMapping("/")
    public String home(HttpSession session, Model model) {
        Object user = session.getAttribute("user");
        if (user == null) {
            return "redirect:/quick-login";
        }
        model.addAttribute("user", user);
        return "index";
    }

    @GetMapping("/quick-login")
    public String quickLoginPage(HttpSession session) {
        // 如果已经登录，重定向到首页
        if (session.getAttribute("user") != null) {
            return "redirect:/";
        }
        return "quick-login";
    }

    @GetMapping("/game")
    public String gamePage(HttpSession session, Model model) {
        Object user = session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "game";
    }

    @GetMapping("/levels")
    public String levelsPage(HttpSession session, Model model) {
        Object user = session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "levels";
    }

    @GetMapping("/leaderboard")
    public String leaderboardPage(HttpSession session, Model model) {
        Object user = session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "leaderboard";
    }
}
