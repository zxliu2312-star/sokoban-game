package com._ZhexiLiu.sokoban_game.entity;  // 确保包名正确

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime lastLoginAt = LocalDateTime.now();

    private Integer totalGamesPlayed = 0;

    private Integer bestScore = 0;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GameRecord> gameRecords = new ArrayList<>();

    // 自定义构造方法
    public User(String username) {
        this.username = username;
    }

    // 实用业务方法
    public void incrementGamesPlayed() {
        this.totalGamesPlayed++;
    }

    public void updateBestScore(int newScore) {
        if (newScore > this.bestScore) {
            this.bestScore = newScore;
        }
    }

    public void updateLastLogin() {
        this.lastLoginAt = LocalDateTime.now();
    }

    public void addGameRecord(GameRecord gameRecord) {
        gameRecords.add(gameRecord);
        gameRecord.setUser(this);
    }

    public void removeGameRecord(GameRecord gameRecord) {
        gameRecords.remove(gameRecord);
        gameRecord.setUser(null);
    }
}