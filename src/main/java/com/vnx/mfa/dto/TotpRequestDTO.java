package com.vnx.mfa.dto;

public record TotpRequestDTO(
        String token,
        int code
) {}
