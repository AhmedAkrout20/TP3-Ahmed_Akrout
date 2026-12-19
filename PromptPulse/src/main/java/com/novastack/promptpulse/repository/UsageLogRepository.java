package com.novastack.promptpulse.repository;

import com.novastack.promptpulse.model.UsageLog;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface UsageLogRepository extends JpaRepository<UsageLog, Long> {

    @Query("""
        SELECT COALESCE(SUM(u.inputTokens + u.outputTokens), 0L)
        FROM UsageLog u
        WHERE u.engineer.id = :engineerId
          AND u.usedAt >= :start AND u.usedAt < :end
        """)
    long sumTokensBetween(@Param("engineerId") Long engineerId,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end);
}