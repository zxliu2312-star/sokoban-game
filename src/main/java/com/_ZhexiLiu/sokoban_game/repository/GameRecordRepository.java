package com._ZhexiLiu.sokoban_game.repository;

import com._ZhexiLiu.sokoban_game.entity.GameRecord;
import com._ZhexiLiu.sokoban_game.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GameRecordRepository extends JpaRepository<GameRecord, Long> {

    // 根据用户、关卡和模式查找记录
    Optional<GameRecord> findByUserIdAndLevelAndMode(Long userId, Integer level, String mode);


    // 根据用户查找所有记录，按关卡排序
    List<GameRecord> findByUserOrderByLevelAsc(User user);

    // 根据用户查找所有记录，按关卡和模式排序
    List<GameRecord> findByUserOrderByLevelAscModeAsc(User user);

    List<GameRecord> findByUserIdOrderByPlayedAtDesc(Long userId);

    // 删除用户的所有记录
    @Modifying
    @Query("DELETE FROM GameRecord gr WHERE gr.user = :user")
    void deleteByUser(@Param("user") User user);

    // 检查用户是否已完成特定关卡
    @Query("SELECT COUNT(gr) > 0 FROM GameRecord gr WHERE gr.user = :user AND gr.level = :level AND gr.completed = true")
    boolean hasCompletedLevel(@Param("user") User user, @Param("level") Integer level);

    Optional<GameRecord> findByUserAndLevelAndMode(User user, Integer level, String mode);

    List<GameRecord> findByUser(User user);

    List<GameRecord> findByUserOrderByPlayedAtDesc(User user);

    List<GameRecord> findByLevelAndCompletedTrueOrderByMovesAscTimeSpentAsc(Integer level);

    List<GameRecord> findByLevelAndModeAndCompletedTrueOrderByMovesAscTimeSpentAsc(Integer level, String mode);
}