package com.microservice.auth.services.impl;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.microservice.auth.services.interfaces.ICrypto;

public class BcryptService implements ICrypto {
    private final BCryptPasswordEncoder passwordEncoder;

    public BcryptService() {
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public String encrypt(String plainText) {
        return passwordEncoder.encode(plainText);
    }

    @Override
    public boolean matches(String plainText, String encryptedText) {
        return passwordEncoder.matches(plainText, encryptedText);
    }
    
}
