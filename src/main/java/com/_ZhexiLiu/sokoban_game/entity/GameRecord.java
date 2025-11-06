package com._ZhexiLiu.sokoban_game.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "game_records")
@Data
@NoArgsConstructor
public class GameRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private Integer level;
    private String mode; // "push", "pull", "swap"
    private Integer moves = 0;
    private Integer timeSpent = 0; // 秒数
    private Boolean completed = false;
    private Integer score = 0; // 新增得分字段

    private LocalDateTime playedAt = LocalDateTime.now();

    // 自定义构造方法（移除Game参数）
    public GameRecord(User user, Integer level, String mode) {
        this.user = user;
        this.level = level;
        this.mode = mode;
    }

    // 实用方法
    public void incrementMoves() {
        this.moves++;
    }

    public void addTime(int seconds) {
        this.timeSpent += seconds;
    }

    public void markAsCompleted() {
        this.completed = true;
        this.score = calculateScore();
    }

    // 计算得分
    public Integer calculateScore() {
        if (!completed) return 0;

        int baseScore = 1000;
        int movePenalty = Math.max(0, moves - level * 10) * 5;
        int timeBonus = Math.max(0, 300 - timeSpent) * 2;

        return Math.max(0, baseScore - movePenalty + timeBonus);
    }

    // 获取格式化时间
    public String getFormattedTime() {
        int minutes = timeSpent / 60;
        int seconds = timeSpent % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}