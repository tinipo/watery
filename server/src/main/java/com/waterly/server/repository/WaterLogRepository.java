package com.waterly.server.repository;

import com.waterly.server.model.WaterLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WaterLogRepository extends JpaRepository<WaterLog, Integer> {

    @Query("SELECT w FROM WaterLog w WHERE w.user.id = :userId ORDER BY w.recordedAt DESC")
    List<WaterLog> findByUserIdOrderByRecordedAtDesc(@Param("userId") Integer userId);

    @Query("SELECT COALESCE(SUM(w.volumeMl), 0) FROM WaterLog w " +
           "WHERE w.user.id = :userId AND w.recordedAt >= :startOfDay")
    Integer sumTodayVolume(@Param("userId") Integer userId,
                           @Param("startOfDay") LocalDateTime startOfDay);
}
