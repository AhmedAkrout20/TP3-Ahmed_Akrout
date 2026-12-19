package com.novastack.promptpulse.mcpserver.tools;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.repository.EngineerRepository;
import com.novastack.promptpulse.mcpserver.repository.UsageLogRepository;
import java.time.YearMonth;
import org.springframework.stereotype.Component;

@Component
public class MonthlyUsageTools {

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public MonthlyUsageTools(EngineerRepository engineerRepository,
                             UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @McpTool(name = "get_monthly_usage",
            description = "Returns the tokens an engineer consumed in the current month, their monthly limit and the percentage used.")
    public String getMonthlyUsage(
            @McpToolParam(description = "Full name of the engineer, for example Nour Ben Salah", required = true)
            String fullName) {

        System.out.println("MCP tool get_monthly_usage called for: " + fullName);

        return engineerRepository.findByFullNameIgnoreCase(fullName)
                .map(this::describe)
                .orElse("No engineer named " + fullName + " was found.");
    }

    private String describe(Engineer e) {
        YearMonth month = YearMonth.now();
        long used = usageLogRepository.sumTokensBetween(e.getId(),
                month.atDay(1).atStartOfDay(),
                month.plusMonths(1).atDay(1).atStartOfDay());
        long limit = e.getMonthlyTokenLimit();
        double percent = limit == 0 ? 0 : Math.round(used * 1000.0 / limit) / 10.0;
        return e.getFullName() + " used " + used + " tokens this month out of "
                + limit + " (" + percent + "%).";
    }
}