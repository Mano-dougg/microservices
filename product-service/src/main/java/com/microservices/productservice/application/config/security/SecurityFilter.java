package com.microservices.productservice.application.config.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.filter.OncePerRequestFilter;

import com.microservices.productservice.infrastructure.services.TokenService;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filtro de segurança que extrai informações do usuário dos headers HTTP
 * Esses headers são adicionados pelo API Gateway após validar o token
 */
@Slf4j
public class SecurityFilter extends OncePerRequestFilter {

    @Autowired
    private TokenService tokenService;

    public SecurityFilter() {
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, 
            HttpServletResponse response, 
            FilterChain filterChain
    ) throws ServletException, IOException {
        
        try {
            // Extrai informações do usuário dos headers
            var token = this.recoverToken(request);
            System.out.println("Token recuperado do header: " + token);
            PayloadToken payload = tokenService.getPayload(token);

            System.out.println("Payload recuperado: " + payload);

            var userEmail = payload.username();
            List<String> userRoles = payload.roles();

            log.debug("Autenticando usuário via headers: {}", payload);

            // Converte roles do header em authorities
            List<SimpleGrantedAuthority> authorities = extractAuthorities(userRoles);
            
            // Cria o objeto User do Spring Security
            User user = new User(userEmail, "", authorities);
            
            // Configura o contexto de segurança
            UsernamePasswordAuthenticationToken authentication = 
                new UsernamePasswordAuthenticationToken(user, null, authorities);
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            log.debug("Usuário autenticado: {} com roles: {}", userEmail, authorities);
        } catch (Exception e) {
            System.out.println("Erro ao processar autenticação via headers: " + e.getMessage());
        }
        
        filterChain.doFilter(request, response);
    }

    private List<SimpleGrantedAuthority> extractAuthorities(List<String> rolesHeader ) {
        if (rolesHeader == null || rolesHeader.isEmpty()) {
            return List.of(new SimpleGrantedAuthority("ROLE_USER")); // Role padrão
        }
        
        // Adiciona o prefixo ROLE_ se não existir
        return rolesHeader
                .stream()
                .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }

    private String recoverToken(HttpServletRequest request) {
        var authHeader = request.getHeader("Authorization");
        if (authHeader == null) return null;

        return authHeader.replace("Bearer ", "");
    }
}

