package com.microservice.auth.services.interfaces;

import com.microservice.auth.domain.model.User;
import com.microservice.auth.services.DTO.PayloadToken;

public interface ITokenService {
    String generateToken(User user);
    String extractToken(String token);
    PayloadToken validateToken(String token);
}
