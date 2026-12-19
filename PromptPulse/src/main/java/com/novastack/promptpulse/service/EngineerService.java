package com.novastack.promptpulse.service;

import com.novastack.promptpulse.dto.EngineerResponse;
import com.novastack.promptpulse.repository.EngineerRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EngineerService {

    private final EngineerRepository engineerRepository;

    public EngineerService(EngineerRepository engineerRepository) {
        this.engineerRepository = engineerRepository;
    }

    @Transactional(readOnly = true)
    public List<EngineerResponse> getAllEngineers() {
        return engineerRepository.findAll().stream()
                .map(e -> new EngineerResponse(e.getId(), e.getFullName(), e.getTeam(),
                        e.getMonthlyTokenLimit(), e.isActive()))
                .toList();
    }
}