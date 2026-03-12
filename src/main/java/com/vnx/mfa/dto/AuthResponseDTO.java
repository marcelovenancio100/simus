package com.vnx.mfa.dto;

public record AuthResponseDTO(
        boolean mfaRequired,
        String token,
        String jwt
) {}
