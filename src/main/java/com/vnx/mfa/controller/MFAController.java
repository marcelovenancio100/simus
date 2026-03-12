package com.vnx.mfa.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vnx.mfa.dto.AuthResponseDTO;
import com.vnx.mfa.dto.SetupRequestDTO;
import com.vnx.mfa.dto.TotpRequestDTO;
import com.vnx.mfa.service.JWTService;
import com.vnx.mfa.service.MFAService;
import com.vnx.mfa.service.TokenService;
import com.vnx.mfa.service.UserService;
import com.vnx.mfa.util.QRCodeUtils;

@RestController
@RequestMapping("/mfa")
public class MFAController {

    private final MFAService mfaService;
    private final JWTService jwtService;
    private final TokenService tokenService;
    private final UserService userService;

    public MFAController(MFAService mfaService, JWTService jwtService, TokenService tokenService, UserService userService) {
        this.mfaService = mfaService;
        this.jwtService = jwtService;
        this.tokenService = tokenService;
        this.userService = userService;
    }

    @PostMapping("/setup")
    public String setupMFA(@RequestParam String email) {
        String secret = mfaService.generateSecret();
        userService.saveMFASecret(email, secret);
        return QRCodeUtils.generateQrUrl(secret, email);
    }
    
    @PostMapping("/confirm")
    public void confirm(@RequestBody SetupRequestDTO setupRequestDTO) {
        boolean valid = mfaService.verifyCode(setupRequestDTO.secret(), setupRequestDTO.code());

        if(!valid) {
            throw new RuntimeException("Invalid code");
        }

        userService.enableMFA(setupRequestDTO.secret());
    }

    @PostMapping("/verify")
    public AuthResponseDTO verify(@RequestBody TotpRequestDTO dto) {
    	String email = tokenService.getEmail(dto.token());

    	if (email == null) {
            throw new RuntimeException("Invalid MFA token");
        }
    	
        String secret = userService.getSecretByEmail(email);
        boolean valid = mfaService.verifyCode(secret, dto.code());
        
        if (!valid) {
            throw new RuntimeException("Invalid MFA code");
        }
        
        tokenService.removeToken(dto.token());
        String jwt = jwtService.generateToken(email);
        return new AuthResponseDTO(false, null, jwt);
    }
}
