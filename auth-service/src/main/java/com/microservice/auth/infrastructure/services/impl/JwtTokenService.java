package com.microservice.auth.services.impl;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.microservice.auth.domain.model.User;
import com.microservice.auth.services.DTO.PayloadToken;
import com.microservice.auth.services.interfaces.ITokenService;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.math.BigInteger;
import java.util.Collections;
import java.util.List;
import com.auth0.jwt.interfaces.DecodedJWT;

import org.springframework.boot.autoconfigure.security.oauth2.resource.OAuth2ResourceServerProperties.Jwt;
import org.springframework.security.core.GrantedAuthority;

public class JwtTokenService implements ITokenService {

    private String secret;

    public JwtTokenService(String secret) {
        this.secret = secret;
    }

    @Override
    public String generateToken(User user) {
        try {
            List<String> roles = user.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .toList();

            System.out.println(roles);

            Algorithm algorithm = Algorithm.HMAC256(secret);
            String token = JWT.create()
                    .withIssuer("auth-api")
                    .withSubject(user.getUsername())
                    .withClaim("id", user.getId().toString())
                    .withClaim("roles", roles)
                    .withExpiresAt(genExpirationDate())
                    .sign(algorithm);

            return token;
        }
        catch (JWTCreationException exception) {
            throw new RuntimeException("Error while generating token", exception);
        }
    }

    @Override
    public PayloadToken validateToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            var jwt = JWT.require(algorithm)
                    .withIssuer("auth-api")
                    .build()
                    .verify(token);
            
            String id = jwt.getClaim("id").asString();
            List<String> roles = jwt.getClaim("roles").asList(String.class);

            var expiresAt = jwt.getExpiresAt();
            BigInteger expiration = expiresAt != null
                    ? BigInteger.valueOf(expiresAt.toInstant().getEpochSecond())
                    : BigInteger.ZERO;

            return new PayloadToken(id, jwt.getSubject(), roles != null ? roles : Collections.emptyList(), expiration);
        } catch (JWTVerificationException exception) {
            throw new RuntimeException("Invalid or expired token", exception);
        }
    }

    @Override
    public String extractToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.require(algorithm)
                    .withIssuer("auth-api")
                    .build()
                    .verify(token)
                    .getSubject();
        }
        catch (JWTVerificationException exception) {
            throw new RuntimeException("Invalid or expired token", exception);
        }
    }

    private Instant genExpirationDate() {
        return LocalDateTime.now().plusHours(24).toInstant(ZoneOffset.of("-03:00"));
    }
}
