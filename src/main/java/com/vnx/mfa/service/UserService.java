package com.vnx.mfa.service;

import org.springframework.stereotype.Service;

import com.vnx.mfa.entity.User;
import com.vnx.mfa.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    public String getMfaSecret(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        return user.getMfaSecret();
    }

    public void saveMFASecret(String email, String secret) {
    	User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        user.setMfaSecret(secret);
        userRepository.save(user);
    }

    public void enableMFA(String mfaSecret) {
    	User user = userRepository.findByMfaSecret(mfaSecret).orElseThrow(() -> new RuntimeException("User not found"));
        user.setMfaEnabled(true);
        userRepository.save(user);
    }
    
    public boolean isMFAEnabled(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        return user.isMfaEnabled();
    }
    
    public String getSecretByEmail(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        return user.getMfaSecret();
    }
}
