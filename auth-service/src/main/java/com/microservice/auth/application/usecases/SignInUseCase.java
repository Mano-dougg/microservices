package com.microservice.auth.application.usecases;

import com.microservice.auth.application.usecases.DTO.SignInDTO;
import com.microservice.auth.domain.model.User;
import com.microservice.auth.repository.interfaces.IUserRepository;
import com.microservice.auth.services.interfaces.ICrypto;
import com.microservice.auth.services.interfaces.ITokenService;

public class SignInUseCase {
    private final IUserRepository userRepository;
    private final ITokenService tokenService;
    private final ICrypto cryptoService;

    public SignInUseCase(IUserRepository userRepository, ITokenService tokenService, ICrypto cryptoService) {
        this.userRepository = userRepository;
        this.tokenService = tokenService;
        this.cryptoService = cryptoService;
    }

    public String execute(SignInDTO signInDTO) {
        User user = this.userRepository.findByEmail(signInDTO.email()).orElseThrow(() -> new RuntimeException("Error ao encontrar Usuário"));

        if (this.cryptoService.matches(signInDTO.password(), user.getPassword())) {
            String token = this.tokenService.generateToken(user);
            return token;
        }
        return null;
    }
}
