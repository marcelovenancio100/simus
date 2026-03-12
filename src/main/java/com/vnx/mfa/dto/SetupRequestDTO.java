package com.vnx.mfa.dto;

public record SetupRequestDTO(
        String secret,
        int code
) {}
