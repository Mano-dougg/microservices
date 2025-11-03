package com.microservice.auth.services.interfaces;

public interface ICrypto {
    String encrypt(String plainText);
    boolean matches(String plainText, String encryptedText);
}
