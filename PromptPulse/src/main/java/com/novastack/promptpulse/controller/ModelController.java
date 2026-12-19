package com.novastack.promptpulse.controller;

import com.novastack.promptpulse.dto.ModelResponse;
import com.novastack.promptpulse.service.ModelService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/models")
public class ModelController {

    private final ModelService modelService;

    public ModelController(ModelService modelService) {
        this.modelService = modelService;
    }

    @GetMapping
    public List<ModelResponse> getAll() {
        return modelService.getAllModels();
    }
}