package com.vnx.mfa.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.vnx.mfa.dto.LoginRequestDTO;
import com.vnx.mfa.dto.LoginResponseDTO;
import com.vnx.mfa.dto.RegisterRequestDTO;
import com.vnx.mfa.dto.RegisterResponseDTO;
import com.vnx.mfa.entity.User;
import com.vnx.mfa.repository.UserRepository;
import com.vnx.mfa.util.QRCodeUtils;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JWTService jwtService;
    private final MFAService mfaService;
    private final TokenService tokenService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JWTService jwtService, MFAService mfaService, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mfaService = mfaService;
        this.tokenService = tokenService;
    }
    
    public RegisterResponseDTO register(@RequestBody RegisterRequestDTO registerRequestDTO) {
        String secret = mfaService.generateSecret();

        User user = new User();
        user.setEmail(registerRequestDTO.email());
        user.setPassword(passwordEncoder.encode(registerRequestDTO.password()));
        user.setMfaSecret(secret);
        user.setMfaEnabled(false);
        userRepository.save(user);

        String qrUrl = QRCodeUtils.generateQrUrl(secret, registerRequestDTO.email());
        return new RegisterResponseDTO(secret, qrUrl);
    }

    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) {
        User user = userRepository.findByEmail(loginRequestDTO.email()).orElseThrow(() -> new RuntimeException("User not found"));

        if(!passwordEncoder.matches(loginRequestDTO.password(), user.getPassword())) {
        	throw new RuntimeException("invalid password");
        }

        if(user.isMfaEnabled()) {
            String tempToken = tokenService.createTempToken(user.getEmail());
            return new LoginResponseDTO(true, tempToken, null);
        }

        String jwt = jwtService.generateToken(user.getEmail());
        return new LoginResponseDTO(false, null, jwt);
    }
}
