package com.novastack.promptpulse.service;

import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.dto.UsageRequest;
import com.novastack.promptpulse.dto.UsageResponse;
import com.novastack.promptpulse.exception.InvalidRequestException;
import com.novastack.promptpulse.exception.ResourceNotFoundException;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.model.LlmModel;
import com.novastack.promptpulse.model.UsageLog;
import com.novastack.promptpulse.repository.EngineerRepository;
import com.novastack.promptpulse.repository.LlmModelRepository;
import com.novastack.promptpulse.repository.UsageLogRepository;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsageService {

    private final EngineerRepository engineerRepository;
    private final LlmModelRepository modelRepository;
    private final UsageLogRepository usageLogRepository;

    public UsageService(EngineerRepository engineerRepository,
                        LlmModelRepository modelRepository,
                        UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.modelRepository = modelRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @Transactional
    public UsageLog recordUsage(Long engineerId, Long modelId,
                                Long inputTokens, Long outputTokens, String purpose) {
        if (engineerId == null || modelId == null || inputTokens == null || outputTokens == null) {
            throw new InvalidRequestException(
                    "engineerId, modelId, inputTokens and outputTokens are required");
        }
        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() -> new ResourceNotFoundException("Engineer " + engineerId + " not found"));
        LlmModel model = modelRepository.findById(modelId)
                .orElseThrow(() -> new ResourceNotFoundException("Model " + modelId + " not found"));

        if (!engineer.isActive()) throw new InvalidRequestException("Engineer is not active");
        if (!model.isActive()) throw new InvalidRequestException("Model is not active");
        if (inputTokens < 0 || outputTokens < 0) {
            throw new InvalidRequestException("Token quantities must not be negative");
        }

        return usageLogRepository.save(
                new UsageLog(engineer, model, inputTokens, outputTokens, purpose, LocalDateTime.now()));
    }

    @Transactional
    public UsageResponse recordUsageAndMap(UsageRequest r) {
        UsageLog saved = recordUsage(r.engineerId(), r.modelId(),
                r.inputTokens(), r.outputTokens(), r.purpose());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<UsageResponse> getAllUsages() {
        return usageLogRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public QuotaResponse getQuota(Long engineerId) {
        Engineer e = engineerRepository.findById(engineerId)
                .orElseThrow(() -> new ResourceNotFoundException("Engineer " + engineerId + " not found"));

        YearMonth month = YearMonth.now();
        long used = usageLogRepository.sumTokensBetween(engineerId,
                month.atDay(1).atStartOfDay(),
                month.plusMonths(1).atDay(1).atStartOfDay());
        long limit = e.getMonthlyTokenLimit();

        long remaining = Math.max(0, limit - used);
        double percent = limit == 0 ? 0 : Math.round(used * 1000.0 / limit) / 10.0;
        String status = used >= limit ? "Quota reached"
                : used * 100 >= limit * 80 ? "Near limit"
                : "Normal";
        return new QuotaResponse(e.getId(), e.getFullName(), used, limit, remaining, percent, status);
    }

    private UsageResponse toResponse(UsageLog u) {
        return new UsageResponse(u.getId(), u.getEngineer().getFullName(),
                u.getModel().getModelName(), u.getInputTokens(), u.getOutputTokens(),
                u.getPurpose(), u.getUsedAt());
    }
}