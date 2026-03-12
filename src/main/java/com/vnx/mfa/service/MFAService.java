package com.vnx.mfa.service;

import org.springframework.stereotype.Service;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorConfig;

@Service
public class MFAService {
	private final GoogleAuthenticator gAuth;

    public MFAService() {
        GoogleAuthenticatorConfig config = new GoogleAuthenticatorConfig.GoogleAuthenticatorConfigBuilder().setWindowSize(1).build();
        this.gAuth = new GoogleAuthenticator(config);
    }

    public String generateSecret() {
        return gAuth.createCredentials().getKey();
    }

    public boolean verifyCode(String secret, int code) {
    	verifyCodeDebug(secret, code);
        return gAuth.authorize(secret, code);
    }
    
    private boolean verifyCodeDebug(String secret, int code) {
    	System.out.println("Secret: " + secret);
    	System.out.println("Code do app: " + code);
    	
        long currentMillis = System.currentTimeMillis();
        long step = currentMillis / 1000 / 30;

        System.out.println("Current millis: " + currentMillis);
        System.out.println("Current TOTP step: " + step);

        // Verifica ±1 step para tolerância
        for (int i = -1; i <= 1; i++) {
            int generatedCode = gAuth.getTotpPassword(secret, step + i);
            System.out.println("Step " + (step + i) + " -> Generated code: " + generatedCode);
            if (generatedCode == code) {
                System.out.println("Code is valid for step " + (step + i));
                return true;
            }
        }

        return false;
    }
}
