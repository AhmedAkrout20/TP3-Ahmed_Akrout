package com.novastack.promptpulse.mcpserver.repository;


import com.novastack.promptpulse.mcpserver.model.UsageLog;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsageLogRepository extends JpaRepository<UsageLog, Long> {

    @Query("""
        select coalesce(sum(u.inputTokens + u.outputTokens), 0)
        from UsageLog u
        where u.engineer.id = :engineerId
          and u.usedAt >= :start and u.usedAt < :end
        """)
    long sumTokensBetween(@Param("engineerId") Long engineerId,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end);
}