package com.microservice.auth.application.config.security;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.microservice.auth.repository.interfaces.IUserRepository;
import com.microservice.auth.services.interfaces.ITokenService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final ITokenService tokenService;
    private final IUserRepository userRepository;

    public SecurityConfig(@Qualifier("tokenService") ITokenService tokenService, @Qualifier("userRepository") IUserRepository userRepository) {
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
      return httpSecurity
              .csrf(csrf -> csrf.disable())
              .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
              .authorizeHttpRequests(authorize -> authorize
                      .requestMatchers(HttpMethod.POST, "/auth/sign-in").permitAll()
                      .requestMatchers(HttpMethod.POST, "/auth/sign-up").permitAll()
                      .requestMatchers(HttpMethod.POST, "/auth/validate-token").permitAll()
                      .anyRequest().authenticated()
              )
              .addFilterBefore(securityFilter(), UsernamePasswordAuthenticationFilter.class)
              .build();
    }

    @Bean
    public SecurityFilter securityFilter() {
        return new SecurityFilter(tokenService, userRepository);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
       return authenticationConfiguration.getAuthenticationManager();
    }

}
