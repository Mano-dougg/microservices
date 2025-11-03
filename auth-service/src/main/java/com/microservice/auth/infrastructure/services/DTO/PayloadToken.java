package com.microservice.auth.services.DTO;

import java.math.BigInteger;
import java.util.List;
import java.util.UUID;

public record PayloadToken(String id, String username, List<String> roles, BigInteger expiration) {
}
