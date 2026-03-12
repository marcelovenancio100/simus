package com.vnx.mfa.util;

import org.springframework.stereotype.Component;

@Component
public class QRCodeUtils {

    public static String generateQrUrl(String secret, String email) {
        String issuer = "mfa";

        return String.format(
                "otpauth://totp/%s:%s?secret=%s&issuer=%s",
                issuer,
                email,
                secret,
                issuer
        );
    }
}
