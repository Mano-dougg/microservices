# 🚀 Configuração de Autenticação com API Gateway

## Arquitetura

```
Cliente → API Gateway → Product Service
              ↓
         Auth Service
```

## Como Funciona

1. **Cliente** envia request com token JWT no header `Authorization: Bearer <token>`
2. **API Gateway** intercepta, valida o token com o Auth Service
3. **Gateway** adiciona headers HTTP com informações do usuário
4. **Product Service** lê os headers e autentica o usuário internamente

## 📋 Configuração do API Gateway

### Opção 1: Spring Cloud Gateway

```java
@Configuration
public class GatewayConfig {
    
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            // Rota para Product Service
            .route("product-service", r -> r
                .path("/products/**")
                .filters(f -> f
                    .filter(new AuthenticationFilter()) // Seu filtro customizado
                )
                .uri("lb://product-service")
            )
            .build();
    }
}

@Component
public class AuthenticationFilter implements GatewayFilter {
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Value("${auth.service.url}")
    private String authServiceUrl;
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Extrai token do header
        String authHeader = request.getHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        
        String token = authHeader.substring(7);
        
        // Valida token com Auth Service
        try {
            PayloadToken payload = validateToken(token);
            
            // Adiciona headers com informações do usuário
            ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-User-Id", payload.userId())
                .header("X-User-Email", payload.username())
                .header("X-User-Roles", String.join(",", payload.roles()))
                .build();
            
            return chain.filter(exchange.mutate().request(modifiedRequest).build());
            
        } catch (Exception e) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }
    
    private PayloadToken validateToken(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        ResponseEntity<PayloadToken> response = restTemplate.exchange(
            authServiceUrl + "/validate-token",
            HttpMethod.POST,
            entity,
            PayloadToken.class
        );
        
        return response.getBody();
    }
}
```

### Opção 2: Kong Gateway (Configuração YAML)

```yaml
services:
  - name: product-service
    url: http://product-service:8080
    routes:
      - name: product-route
        paths:
          - /products
    plugins:
      - name: jwt
        config:
          key_claim_name: kid
          secret_is_base64: false
          uri_param_names:
            - jwt
      - name: request-transformer
        config:
          add:
            headers:
              - X-User-Id:$(claims.sub)
              - X-User-Email:$(claims.email)
              - X-User-Roles:$(claims.roles)
```

### Opção 3: NGINX com Lua

```nginx
location /products/ {
    access_by_lua_block {
        local jwt = require "resty.jwt"
        local token = ngx.var.http_authorization
        
        if not token then
            ngx.status = 401
            ngx.say("Token não fornecido")
            return ngx.exit(401)
        end
        
        token = token:gsub("Bearer ", "")
        local jwt_obj = jwt:verify(secret, token)
        
        if not jwt_obj.verified then
            ngx.status = 401
            ngx.say("Token inválido")
            return ngx.exit(401)
        end
        
        -- Adiciona headers
        ngx.req.set_header("X-User-Id", jwt_obj.payload.sub)
        ngx.req.set_header("X-User-Email", jwt_obj.payload.email)
        ngx.req.set_header("X-User-Roles", table.concat(jwt_obj.payload.roles, ","))
    }
    
    proxy_pass http://product-service:8080;
}
```

## 🔧 Headers Enviados pelo Gateway

O Gateway deve adicionar estes headers em cada request:

| Header | Descrição | Exemplo |
|--------|-----------|---------|
| `X-User-Id` | ID único do usuário | `123e4567-e89b-12d3-a456-426614174000` |
| `X-User-Email` | Email/username do usuário | `usuario@exemplo.com` |
| `X-User-Roles` | Roles separadas por vírgula | `USER,ADMIN` |

## 📝 Usando no Product Service

### 1. Acesso básico ao usuário autenticado

```java
@GetMapping
public ResponseEntity<?> list(@AuthenticationPrincipal User user) {
    String email = user.getUsername();
    Collection<?> roles = user.getAuthorities();
    
    // Sua lógica aqui
    return ResponseEntity.ok(products);
}
```

### 2. Proteção por roles com anotação

```java
@PostMapping
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> create(@RequestBody ProductRequest request) {
    // Apenas usuários com role ADMIN podem acessar
    return ResponseEntity.ok(product);
}
```

### 3. Verificação manual de permissões

```java
@PutMapping("/{id}")
public ResponseEntity<?> update(
    @PathVariable String id,
    Authentication auth
) {
    boolean isAdmin = auth.getAuthorities().stream()
        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    
    if (!isAdmin) {
        return ResponseEntity.status(403).build();
    }
    
    return ResponseEntity.ok(product);
}
```

## 🔒 Segurança Adicional

### 1. Validar origem do request (apenas do Gateway)

```java
@Component
public class GatewayOnlyFilter implements Filter {
    
    @Value("${gateway.secret}")
    private String gatewaySecret;
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        
        String gatewayHeader = httpRequest.getHeader("X-Gateway-Secret");
        
        if (!gatewaySecret.equals(gatewayHeader)) {
            ((HttpServletResponse) response).setStatus(403);
            return;
        }
        
        chain.doFilter(request, response);
    }
}
```

### 2. Validar assinatura dos headers (HMAC)

```java
@Component
public class HeaderSignatureValidator {
    
    @Value("${gateway.signature.key}")
    private String signatureKey;
    
    public boolean validateSignature(HttpServletRequest request) {
        String userId = request.getHeader("X-User-Id");
        String email = request.getHeader("X-User-Email");
        String roles = request.getHeader("X-User-Roles");
        String signature = request.getHeader("X-Signature");
        
        String data = userId + email + roles;
        String expectedSignature = HmacUtils.hmacSha256Hex(signatureKey, data);
        
        return expectedSignature.equals(signature);
    }
}
```

## ⚙️ Configuração application.properties

```properties
# Product Service
server.port=8081

# Gateway Secret (para validar que o request veio do gateway)
gateway.secret=${GATEWAY_SECRET:change-me-in-production}

# Logging
logging.level.com.microservices.productservice.application.config.security=DEBUG
```

## 🧪 Testando Localmente (sem Gateway)

Para testar sem Gateway, você pode adicionar os headers manualmente:

```bash
curl -X GET http://localhost:8081/products \
  -H "X-User-Id: 123" \
  -H "X-User-Email: admin@example.com" \
  -H "X-User-Roles: ADMIN,USER"
```

## 📊 Comparação de Abordagens

| Abordagem | Vantagens | Desvantagens |
|-----------|-----------|--------------|
| **Headers do Gateway** | ✅ Performance<br>✅ Menos acoplamento<br>✅ Validação centralizada | ⚠️ Requer Gateway<br>⚠️ Segurança de rede |
| **Validação local JWT** | ✅ Independente<br>✅ Não precisa Gateway | ❌ Código duplicado<br>❌ Cada serviço valida |
| **Chamada ao Auth Service** | ✅ Tokens opacos<br>✅ Revogação imediata | ❌ Latência<br>❌ Dependência em tempo real |

## 🎯 Recomendação

Para microserviços em produção, use **API Gateway com headers** porque:
- ✅ Valida token uma única vez
- ✅ Reduz latência nos serviços internos
- ✅ Centraliza lógica de autenticação
- ✅ Facilita adicionar novos serviços
- ✅ Permite usar tokens opacos ou JWT

## 📚 Próximos Passos

1. Implementar o API Gateway (Spring Cloud Gateway ou Kong)
2. Configurar comunicação segura entre Gateway e serviços (mTLS)
3. Adicionar rate limiting no Gateway
4. Implementar circuit breaker
5. Configurar observabilidade (traces distribuídos)
