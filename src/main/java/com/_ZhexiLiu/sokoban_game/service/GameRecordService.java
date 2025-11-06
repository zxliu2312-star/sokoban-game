package com._ZhexiLiu.sokoban_game.service;

import com._ZhexiLiu.sokoban_game.entity.GameRecord;
import com._ZhexiLiu.sokoban_game.entity.User;
import com._ZhexiLiu.sokoban_game.repository.GameRecordRepository;
import com._ZhexiLiu.sokoban_game.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class GameRecordService {

    @Autowired
    private GameRecordRepository gameRecordRepository;

    @Autowired
    private UserRepository userRepository;

    // 保存游戏记录
    public GameRecord saveGameRecord(User user, Integer level, String mode,
                                     Integer moves, Integer timeSpent, Boolean completed) {
        // 查找是否已有该关卡和模式的记录
        Optional<GameRecord> existingRecord = gameRecordRepository.findByUserAndLevelAndMode(user, level, mode);

        GameRecord record;
        boolean isNewRecord = false; // 标记是否是新增关卡记录

        if (existingRecord.isPresent()) {
            record = existingRecord.get();
            // 只有当新记录完成且比旧记录更好时，才更新
            if (completed) {
                if (!record.getCompleted() || moves < record.getMoves() ||
                        (moves.equals(record.getMoves()) && timeSpent < record.getTimeSpent())) {
                    record.setMoves(moves);
                    record.setTimeSpent(timeSpent);
                    record.markAsCompleted(); // 自动计算分数
                    record.setPlayedAt(LocalDateTime.now());
                }
            } else {
                // 更新未完成的记录
                record.setMoves(moves);
                record.setTimeSpent(timeSpent);
                record.setPlayedAt(LocalDateTime.now());
            }
        } else {
            // 创建新记录 - 这是新增关卡记录
            record = new GameRecord(user, level, mode);
            record.setMoves(moves);
            record.setTimeSpent(timeSpent);
            if (completed) {
                record.markAsCompleted();
            }
            record.setPlayedAt(LocalDateTime.now());

            isNewRecord = true; // 标记为新关卡记录

            // 自增用户总游戏次数并同步到数据库
            user.incrementGamesPlayed();
            userRepository.save(user);
            System.out.println("新增关卡记录，用户 " + user.getUsername() +
                    " 总游戏次数增加至: " + user.getTotalGamesPlayed());
        }

        // 更新用户最佳分数（如果已完成）
        if (completed && record.getScore() > user.getBestScore()) {
            user.updateBestScore(record.getScore());
            userRepository.save(user); // 更新最佳分数
        }

        // 保存游戏记录
        return gameRecordRepository.save(record);
    }

    // 获取用户进度
    public UserProgress getUserProgress(User user) {
        List<GameRecord> records = gameRecordRepository.findByUser(user);

        UserProgress progress = new UserProgress();
        progress.setTotalGamesPlayed(records.size());
        progress.setCompletedLevels((int) records.stream()
                .filter(GameRecord::getCompleted)
                .count());

        // 计算每个模式的最佳记录
        progress.setBestRecords(getBestRecordsByMode(records));

        // 计算总得分
        progress.setTotalScore(records.stream()
                .mapToInt(record -> record.getScore() != null ? record.getScore() : 0)
                .sum());

        return progress;
    }

    // 获取用户的所有游戏记录
    public List<GameRecord> getUserRecords(User user) {
        return gameRecordRepository.findByUserOrderByPlayedAtDesc(user);
    }

    // 获取用户的关卡记录
    public List<GameRecord> getUserLevelRecords(User user, Integer level, String mode) {
        List<GameRecord> records = gameRecordRepository.findByUser(user);
        return records.stream()
                .filter(record -> record.getLevel().equals(level) && record.getMode().equals(mode))
                .sorted(Comparator.comparing(GameRecord::getMoves).thenComparing(GameRecord::getTimeSpent))
                .collect(Collectors.toList());
    }

    // 获取排行榜
    public List<LeaderboardEntry> getLeaderboard(Integer level) {
        // 查询该关卡下所有已完成记录，按 moves + timeSpent 排序
        List<GameRecord> records = gameRecordRepository
                .findByLevelAndCompletedTrueOrderByMovesAscTimeSpentAsc(level);

        // 获取前 3 名
        List<GameRecord> topRecords = records.stream()
                .limit(3)
                .collect(Collectors.toList());

        // 通过 userId 查询用户名，拼装 LeaderboardEntry
        List<LeaderboardEntry> leaderboard = new ArrayList<>();
        for (GameRecord record : topRecords) {
            User user = record.getUser(); // Hibernate 自动关联
            leaderboard.add(new LeaderboardEntry(
                    user.getUsername(),
                    record.getLevel(),
                    record.getMode(), // 如果还需要返回 mode 信息可以保留，不需要可以删除
                    record.getMoves(),
                    record.getTimeSpent(),
                    record.getScore(),
                    record.getPlayedAt()
            ));
        }

        return leaderboard;
    }

    // 重置用户进度
    public void resetUserProgress(User user) {
        gameRecordRepository.deleteByUser(user);
        // 重置用户统计
        user.setTotalGamesPlayed(0);
        user.setBestScore(0);
    }

    // 获取用户的最佳记录
    public GameRecord getBestRecord(User user, Integer level, String mode) {
        List<GameRecord> records = getUserLevelRecords(user, level, mode);
        return records.stream()
                .filter(GameRecord::getCompleted)
                .findFirst()
                .orElse(null);
    }

    // 内部方法：按模式获取最佳记录
    private Map<String, GameRecord> getBestRecordsByMode(List<GameRecord> records) {
        Map<String, GameRecord> bestRecords = new HashMap<>();

        Map<String, List<GameRecord>> recordsByMode = records.stream()
                .filter(GameRecord::getCompleted)
                .collect(Collectors.groupingBy(GameRecord::getMode));

        for (Map.Entry<String, List<GameRecord>> entry : recordsByMode.entrySet()) {
            String mode = entry.getKey();
            List<GameRecord> modeRecords = entry.getValue();

            GameRecord bestRecord = modeRecords.stream()
                    .min(Comparator.comparing(GameRecord::getMoves)
                            .thenComparing(GameRecord::getTimeSpent))
                    .orElse(null);

            if (bestRecord != null) {
                bestRecords.put(mode, bestRecord);
            }
        }

        return bestRecords;
    }

    // 内部类：用户进度
    public static class UserProgress {
        private Integer totalGamesPlayed;
        private Integer completedLevels;
        private Integer totalScore;
        private Map<String, GameRecord> bestRecords;

        // getters and setters
        public Integer getTotalGamesPlayed() { return totalGamesPlayed; }
        public void setTotalGamesPlayed(Integer totalGamesPlayed) { this.totalGamesPlayed = totalGamesPlayed; }
        public Integer getCompletedLevels() { return completedLevels; }
        public void setCompletedLevels(Integer completedLevels) { this.completedLevels = completedLevels; }
        public Integer getTotalScore() { return totalScore; }
        public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }
        public Map<String, GameRecord> getBestRecords() { return bestRecords; }
        public void setBestRecords(Map<String, GameRecord> bestRecords) { this.bestRecords = bestRecords; }
    }

    // 内部类：排行榜条目
    public static class LeaderboardEntry {
        private String username;
        private Integer level;
        private String mode;
        private Integer moves;
        private Integer timeSpent;
        private Integer score;
        private LocalDateTime playedAt;

        public LeaderboardEntry(String username, Integer level, String mode,
                                Integer moves, Integer timeSpent, Integer score, LocalDateTime playedAt) {
            this.username = username;
            this.level = level;
            this.mode = mode;
            this.moves = moves;
            this.timeSpent = timeSpent;
            this.score = score;
            this.playedAt = playedAt;
        }

        // getters
        public String getUsername() { return username; }
        public Integer getLevel() { return level; }
        public String getMode() { return mode; }
        public Integer getMoves() { return moves; }
        public Integer getTimeSpent() { return timeSpent; }
        public Integer getScore() { return score; }
        public LocalDateTime getPlayedAt() { return playedAt; }

        public String getFormattedTime() {
            int minutes = timeSpent / 60;
            int seconds = timeSpent % 60;
            return String.format("%02d:%02d", minutes, seconds);
        }
    }
}