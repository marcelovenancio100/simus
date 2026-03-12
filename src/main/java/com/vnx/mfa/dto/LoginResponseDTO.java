package com.vnx.mfa.dto;

public record LoginResponseDTO(
        boolean mfaRequired,
        String token,
        String jwt
) {}
