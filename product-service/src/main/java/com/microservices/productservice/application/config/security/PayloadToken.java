package com.microservices.productservice.application.config.security;

import java.math.BigInteger;
import java.util.List;

public record PayloadToken(String id, String username, List<String> roles, BigInteger expiration) {
}
