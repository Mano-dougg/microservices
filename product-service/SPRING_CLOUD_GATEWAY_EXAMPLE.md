# Exemplo de API Gateway com Spring Cloud Gateway

## 📦 Dependências (pom.xml)

```xml
<dependencies>
    <!-- Spring Cloud Gateway -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-gateway</artifactId>
    </dependency>
    
    <!-- Service Discovery (Eureka) - Opcional -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
    </dependency>
    
    <!-- WebFlux -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webflux</artifactId>
    </dependency>
</dependencies>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-dependencies</artifactId>
            <version>2023.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

## 🔧 Configuração do Gateway

### application.yml

```yaml
spring:
  application:
    name: api-gateway
  cloud:
    gateway:
      routes:
        # Rota para Product Service
        - id: product-service
          uri: lb://product-service  # Load balanced via Eureka
          predicates:
            - Path=/api/products/**
          filters:
            - StripPrefix=1  # Remove /api do path
            - name: AuthenticationFilter  # Nosso filtro customizado
        
        # Rota para Auth Service (sem autenticação)
        - id: auth-service
          uri: lb://auth-service
          predicates:
            - Path=/api/auth/**
          filters:
            - StripPrefix=1
      
      # Global CORS
      globalcors:
        cors-configurations:
          '[/**]':
            allowed-origins: "*"
            allowed-methods:
              - GET
              - POST
              - PUT
              - DELETE
            allowed-headers: "*"
            allow-credentials: true

server:
  port: 8080

# Auth Service URL
auth:
  service:
    url: http://auth-service:8082
    validate-endpoint: /validate-token

# Gateway Secret (compartilhado com os serviços)
gateway:
  secret: ${GATEWAY_SECRET:my-super-secret-key}
```

## 💻 Código do Filtro de Autenticação

### AuthenticationFilter.java

```java
package com.gateway.filters;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@Slf4j
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    @Value("${auth.service.url}")
    private String authServiceUrl;

    @Value("${auth.service.validate-endpoint}")
    private String validateEndpoint;

    @Value("${gateway.secret}")
    private String gatewaySecret;

    private final WebClient webClient;

    public AuthenticationFilter(WebClient.Builder webClientBuilder) {
        super(Config.class);
        this.webClient = webClientBuilder.build();
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            // Extrai token do header
            String authHeader = extractAuthHeader(exchange);
            
            if (authHeader == null) {
                log.warn("Token não fornecido");
                return onError(exchange, "Token não fornecido", HttpStatus.UNAUTHORIZED);
            }

            String token = authHeader.replace("Bearer ", "");

            // Valida token com Auth Service
            return validateToken(token)
                .flatMap(payload -> {
                    // Adiciona headers com informações do usuário
                    ServerWebExchange modifiedExchange = exchange.mutate()
                        .request(builder -> builder
                            .header("X-User-Id", payload.userId())
                            .header("X-User-Email", payload.username())
                            .header("X-User-Roles", String.join(",", payload.roles()))
                            .header("X-Gateway-Secret", gatewaySecret)
                        )
                        .build();

                    log.debug("Usuário autenticado: {} com roles: {}", 
                        payload.username(), payload.roles());

                    return chain.filter(modifiedExchange);
                })
                .onErrorResume(e -> {
                    log.error("Erro ao validar token: {}", e.getMessage());
                    return onError(exchange, "Token inválido", HttpStatus.UNAUTHORIZED);
                });
        };
    }

    private String extractAuthHeader(ServerWebExchange exchange) {
        List<String> headers = exchange.getRequest().getHeaders().get("Authorization");
        if (headers != null && !headers.isEmpty()) {
            return headers.get(0);
        }
        return null;
    }

    private Mono<PayloadToken> validateToken(String token) {
        String url = authServiceUrl + validateEndpoint;

        return webClient.post()
            .uri(url)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
            .retrieve()
            .onStatus(HttpStatusCode::is4xxClientError, response -> {
                return Mono.error(new RuntimeException("Token inválido"));
            })
            .bodyToMono(PayloadToken.class)
            .timeout(java.time.Duration.ofSeconds(5));
    }

    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        String errorResponse = String.format("{\"error\": \"%s\"}", message);
        
        return exchange.getResponse()
            .writeWith(Mono.just(exchange.getResponse()
                .bufferFactory()
                .wrap(errorResponse.getBytes())));
    }

    public static class Config {
        // Configurações customizadas do filtro, se necessário
    }
}
```

### PayloadToken.java (DTO)

```java
package com.gateway.dto;

import java.math.BigInteger;
import java.util.List;

public record PayloadToken(
    String userId,
    String username, 
    List<String> roles, 
    BigInteger expiration
) {}
```

## 🚀 Classe Principal

### GatewayApplication.java

```java
package com.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication
@EnableDiscoveryClient  // Se estiver usando Eureka
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
}
```

## 🐳 Docker Compose Completo

```yaml
version: '3.8'

services:
  # API Gateway
  api-gateway:
    build: ./api-gateway
    ports:
      - "8080:8080"
    environment:
      - GATEWAY_SECRET=my-super-secret-key
      - AUTH_SERVICE_URL=http://auth-service:8082
    depends_on:
      - auth-service
      - product-service
    networks:
      - microservices-network

  # Auth Service
  auth-service:
    build: ./auth-service
    ports:
      - "8082:8082"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - DATABASE_URL=jdbc:postgresql://postgres:5432/authdb
    depends_on:
      - postgres
    networks:
      - microservices-network

  # Product Service
  product-service:
    build: ./product-service
    ports:
      - "8081:8081"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - GATEWAY_SECRET=my-super-secret-key
    networks:
      - microservices-network

  # PostgreSQL
  postgres:
    image: postgres:15
    environment:
      - POSTGRES_USER=admin
      - POSTGRES_PASSWORD=admin123
      - POSTGRES_MULTIPLE_DATABASES=authdb,productdb
    ports:
      - "5432:5432"
    volumes:
      - postgres-data:/var/lib/postgresql/data
    networks:
      - microservices-network

networks:
  microservices-network:
    driver: bridge

volumes:
  postgres-data:
```

## 🧪 Testando

### 1. Login (obtém token)

```bash
curl -X POST http://localhost:8080/api/auth/sign-in \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "admin123"
  }'

# Resposta:
# {
#   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
# }
```

### 2. Acessar produtos (com token)

```bash
TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."

curl -X GET http://localhost:8080/api/products \
  -H "Authorization: Bearer $TOKEN"
```

### 3. Criar produto (apenas ADMIN)

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Notebook",
    "description": "Dell Inspiron",
    "price": 3500.00
  }'
```

## 🔍 Logs Esperados

**No Gateway:**
```
DEBUG - Usuário autenticado: admin@example.com com roles: [ADMIN, USER]
DEBUG - Roteando para product-service com headers customizados
```

**No Product Service:**
```
DEBUG - Autenticando usuário via headers: admin@example.com
DEBUG - Usuário autenticado: admin@example.com com roles: [ROLE_ADMIN, ROLE_USER]
INFO  - Admin admin@example.com criando produto: Notebook
```

## 🛡️ Segurança em Produção

1. **Usar HTTPS**: Sempre use TLS/SSL em produção
2. **Network Policies**: Gateway e serviços em redes privadas
3. **Rate Limiting**: Adicione proteção contra DDoS
4. **Secret Management**: Use Vault ou AWS Secrets Manager
5. **mTLS**: Comunicação entre serviços com certificados
6. **WAF**: Web Application Firewall no Gateway

## 📊 Monitoramento

Adicione estas dependências para observabilidade:

```xml
<!-- Actuator -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>

<!-- Micrometer para métricas -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>

<!-- Distributed Tracing -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-brave</artifactId>
</dependency>
```

E configure no `application.yml`:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    tags:
      application: ${spring.application.name}
```
