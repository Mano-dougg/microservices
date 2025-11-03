package com.microservices.productservice.infrastructure.services;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.microservices.productservice.application.config.security.PayloadToken;

@Service
public class TokenService {
    // Usa host.docker.internal para acessar serviços rodando no host a partir do container
    private String authServiceUrl = "http://host.docker.internal:8081/auth"; 
    private RestTemplate restTemplate;

    public TokenService() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Envia o token dentro de um objeto JSON no body
     * Formato: {"token": "xyz..."}
     */
    public PayloadToken getPayload(String token) {
        // Configura os headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        // Cria o objeto com o token
        TokenRequest tokenRequest = new TokenRequest(token);
        
        // Cria a requisição com o objeto no body
        HttpEntity<TokenRequest> request = new HttpEntity<>(tokenRequest, headers);
        
        // Faz a chamada POST enviando o JSON no body
        return restTemplate.postForObject(
            authServiceUrl + "/validate-token",
            request,
            PayloadToken.class
        );
    }
    
    // DTO para enviar o token no formato JSON
    private record TokenRequest(String token) {}
}
