package com.novastack.promptpulse.mcpserver.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "engineers")
public class Engineer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private long monthlyTokenLimit;

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public long getMonthlyTokenLimit() { return monthlyTokenLimit; }
}