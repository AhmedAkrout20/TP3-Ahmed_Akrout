package com.novastack.promptpulse.dto;

public record QuotaResponse(Long engineerId, String fullName, long consumedTokens,
                            long monthlyTokenLimit, long remainingTokens,
                            double usagePercentage, String status) { }
