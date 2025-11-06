package com._ZhexiLiu.sokoban_game.service;

import com._ZhexiLiu.sokoban_game.entity.GameRecord;
import com._ZhexiLiu.sokoban_game.entity.User;
import com._ZhexiLiu.sokoban_game.repository.GameRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GameService {

    @Autowired
    private GameRecordRepository gameRecordRepository;

    public GameRecord startNewGame(User user, Integer level, String mode) {
        // 检查是否已有记录
        Optional<GameRecord> existingRecord =
                gameRecordRepository.findByUserIdAndLevelAndMode(user.getId(), level, mode);

        if (existingRecord.isPresent()) {
            return existingRecord.get();
        }

        GameRecord record = new GameRecord(user, level, mode);
        return gameRecordRepository.save(record);
    }

    public GameRecord updateGameProgress(Long recordId, Integer moves, Integer timeSpent, Boolean completed) {
        Optional<GameRecord> recordOpt = gameRecordRepository.findById(recordId);
        if (recordOpt.isPresent()) {
            GameRecord record = recordOpt.get();
            record.setMoves(moves);
            record.setTimeSpent(timeSpent);
            record.setCompleted(completed);
            return gameRecordRepository.save(record);
        }
        throw new RuntimeException("游戏记录不存在");
    }

    public List<GameRecord> getUserGameHistory(Long userId) {
        return gameRecordRepository.findByUserIdOrderByPlayedAtDesc(userId);
    }

    public List<GameRecord> getLeaderboard(Integer level, String mode) {
        return gameRecordRepository.findByLevelAndModeAndCompletedTrueOrderByMovesAscTimeSpentAsc(level, mode);
    }
}
