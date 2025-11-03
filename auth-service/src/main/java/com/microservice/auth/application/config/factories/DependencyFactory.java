package com.microservice.auth.application.config.factories;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.microservice.auth.repository.interfaces.IUserRepository;
import com.microservice.auth.repository.impl.UserRepositoryJpa;
import com.microservice.auth.services.interfaces.ICrypto;
import com.microservice.auth.services.interfaces.ITokenService;
import com.microservice.auth.services.impl.BcryptService;
import com.microservice.auth.services.impl.JwtTokenService;
import com.microservice.auth.application.usecases.SignInUseCase;
import com.microservice.auth.application.usecases.SignUpUseCase;
import com.microservice.auth.repository.impl.UserRepositoryImpl;

@Configuration
public class DependencyFactory {

    @Value("${api.security.token.secret}")
    private String jwtSecret;

    // Crypto Service Factory
    @Bean
    @Primary
    public ICrypto cryptoService() {
        return new BcryptService();
    }

    // User Repository Factory
    @Bean
    @Primary
    public IUserRepository userRepository(UserRepositoryJpa userRepositoryJpa) {
        return new UserRepositoryImpl(userRepositoryJpa);
    }

    // Token Service Factory
    @Bean
    @Primary
    public ITokenService tokenService() {
        return new JwtTokenService(jwtSecret);
    }

    // Use Cases Factories
    @Bean
    public SignUpUseCase signUpUseCase(IUserRepository userRepository, ICrypto cryptoService) {
        return new SignUpUseCase(userRepository, cryptoService);
    }

    @Bean
    public SignInUseCase signInUseCase(IUserRepository userRepository, ITokenService tokenService, ICrypto cryptoService) {
        return new SignInUseCase(userRepository, tokenService, cryptoService);
    }

}
