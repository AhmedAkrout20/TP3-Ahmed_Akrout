package com.novastack.promptpulse.dto;

public record ErrorResponse(int status, String error, String message) { }