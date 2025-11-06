package com._ZhexiLiu.sokoban_game.controller;

import com._ZhexiLiu.sokoban_game.entity.GameRecord;
import com._ZhexiLiu.sokoban_game.entity.User;
import com._ZhexiLiu.sokoban_game.service.GameRecordService;
import com._ZhexiLiu.sokoban_game.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class GameRecordController {

    @Autowired
    private GameRecordService gameRecordService;

    @Autowired
    private UserService userService;

    // 保存游戏记录
    @PostMapping("/record")
    public ResponseEntity<?> saveGameRecord(@RequestBody GameRecordRequest request, HttpSession session) {
        try {
            User user = (User) session.getAttribute("user");
            if (user == null) {
                return ResponseEntity.status(401).body(createErrorResponse("请先登录"));
            }

            GameRecord record = gameRecordService.saveGameRecord(
                    user,
                    request.getLevel(),
                    request.getMode(),
                    request.getMoves(),
                    request.getTimeSpent(),
                    request.getCompleted()
            );

            // 检查是否是个人最佳记录
            GameRecord previousBest = gameRecordService.getBestRecord(user, request.getLevel(), request.getMode());
            boolean isPersonalBest = (previousBest == null) ||
                    (record.getCompleted() &&
                            (record.getMoves() < previousBest.getMoves() ||
                                    (record.getMoves().equals(previousBest.getMoves()) &&
                                            record.getTimeSpent() < previousBest.getTimeSpent())));

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("gameRecord", record);
            response.put("isPersonalBest", isPersonalBest);
            response.put("message", "游戏记录保存成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse("保存游戏记录失败: " + e.getMessage()));
        }
    }

    // 获取用户的所有游戏记录
    @GetMapping("/records")
    public ResponseEntity<?> getUserRecords(HttpSession session) {
        try {
            User user = (User) session.getAttribute("user");
            if (user == null) {
                return ResponseEntity.status(401).body(createErrorResponse("请先登录"));
            }

            List<GameRecord> records = gameRecordService.getUserRecords(user);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("records", records);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse("获取游戏记录失败: " + e.getMessage()));
        }
    }

    @GetMapping("/progress/{userId}")
    public ResponseEntity<?> getUserProgressByUserId(@PathVariable Long userId) {
        try {
            User user = userService.findById(userId);
            if (user == null) {
                return ResponseEntity.status(404).body(createErrorResponse("用户未找到"));
            }

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("totalGamesPlayed", user.getTotalGamesPlayed());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("user", userInfo);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse("获取用户进度失败: " + e.getMessage()));
        }
    }

    // 获取排行榜
    @GetMapping("/leaderboard/{level}")
    public ResponseEntity<?> getLeaderboard(@PathVariable Integer level) {
        try {
            List<GameRecordService.LeaderboardEntry> leaderboard = gameRecordService.getLeaderboard(level);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("leaderboard", leaderboard);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse("获取排行榜失败: " + e.getMessage()));
        }
    }

    // 重置用户进度
    @PostMapping("/reset-progress")
    public ResponseEntity<?> resetProgress(HttpSession session) {
        try {
            User user = (User) session.getAttribute("user");
            if (user == null) {
                return ResponseEntity.status(401).body(createErrorResponse("请先登录"));
            }

            gameRecordService.resetUserProgress(user);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "游戏进度已重置");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse("重置进度失败: " + e.getMessage()));
        }
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }

    // 请求DTO
    public static class GameRecordRequest {
        private Integer level;
        private String mode;
        private Integer moves;
        private Integer timeSpent;
        private Boolean completed;

        // Getters and Setters
        public Integer getLevel() { return level; }
        public void setLevel(Integer level) { this.level = level; }
        public String getMode() { return mode; }
        public void setMode(String mode) { this.mode = mode; }
        public Integer getMoves() { return moves; }
        public void setMoves(Integer moves) { this.moves = moves; }
        public Integer getTimeSpent() { return timeSpent; }
        public void setTimeSpent(Integer timeSpent) { this.timeSpent = timeSpent; }
        public Boolean getCompleted() { return completed; }
        public void setCompleted(Boolean completed) { this.completed = completed; }
    }
}