package com.vnx.mfa.dto;

public record RegisterResponseDTO(
        String secret,
        String qrUrl
) {}
