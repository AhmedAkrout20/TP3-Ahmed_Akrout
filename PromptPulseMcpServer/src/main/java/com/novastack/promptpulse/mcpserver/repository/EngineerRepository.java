package com.novastack.promptpulse.mcpserver.repository;


import com.novastack.promptpulse.mcpserver.model.Engineer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EngineerRepository extends JpaRepository<Engineer, Long> {
    Optional<Engineer> findByFullNameIgnoreCase(String fullName);
}