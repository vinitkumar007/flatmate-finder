package com.flatmate.dto;

public record TokenResponse(String accessToken, String refreshToken, String role) {}
