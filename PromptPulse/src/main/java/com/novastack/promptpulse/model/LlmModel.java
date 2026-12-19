
package com.novastack.promptpulse.model;

import java.util.*;
import jakarta.persistence.*;

@Entity
@Table(name = "llm_models")
public class LlmModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "provider", nullable = false)
    private String provider;

    @Column(name = "model_name")
    private String modelName;

    private boolean active = true;

    @ManyToMany(mappedBy = "models")
    private Set<Engineer> engineers = new HashSet<>();

    @OneToMany(mappedBy = "model")
    private List<UsageLog> usageLogs = new ArrayList<>();

    // Default constructor
    public LlmModel() {
    }

    // Parameterized constructor
    public LlmModel(String provider, String modelName, boolean active) {
        this.provider = provider;
        this.modelName = modelName;
        this.active = active;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Set<Engineer> getEngineers() {
        return engineers;
    }

    public void setEngineers(Set<Engineer> engineers) {
        this.engineers = engineers;
    }

    public List<UsageLog> getUsageLogs() {
        return usageLogs;
    }

    public void setUsageLogs(List<UsageLog> usageLogs) {
        this.usageLogs = usageLogs;
    }
}
