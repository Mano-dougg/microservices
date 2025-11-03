package com.microservice.auth.application.usecases;

import com.microservice.auth.application.usecases.DTO.SignUpDTO;
import com.microservice.auth.domain.enums.Roles;
import com.microservice.auth.domain.model.User;
import com.microservice.auth.repository.interfaces.IUserRepository;
import com.microservice.auth.services.interfaces.ICrypto;

public class SignUpUseCase {
    private final IUserRepository userRepository;
    private final ICrypto cryptoService;

    public SignUpUseCase(IUserRepository userRepository, ICrypto cryptoService) {
        this.userRepository = userRepository;
        this.cryptoService = cryptoService;
    }

    public void execute(SignUpDTO signUpDTO) {
        if (this.userRepository.findByEmail(signUpDTO.email()).isPresent()) {
            throw new RuntimeException("Usuário já existe");
        }

        String encryptedPassword = this.cryptoService.encrypt(signUpDTO.password());
        User user = new User(signUpDTO.email(), signUpDTO.name(), encryptedPassword, Roles.USER);

        this.userRepository.save(user);
    }
}
