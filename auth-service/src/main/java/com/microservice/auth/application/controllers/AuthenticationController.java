package com.microservice.auth.application.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.microservice.auth.application.usecases.SignInUseCase;
import com.microservice.auth.application.usecases.SignUpUseCase;
import com.microservice.auth.application.usecases.DTO.SignInDTO;
import com.microservice.auth.application.usecases.DTO.SignUpDTO;
import com.microservice.auth.application.usecases.DTO.ValidateTokenDTO;
import com.microservice.auth.services.DTO.PayloadToken;
import com.microservice.auth.services.interfaces.ITokenService;

@RestController
@RequestMapping("auth")
public class AuthenticationController {

    private final SignUpUseCase signUpUseCase;
    private final SignInUseCase signInUseCase;
    private final ITokenService tokenService;

    public AuthenticationController(SignUpUseCase signUpUseCase, SignInUseCase signInUseCase, ITokenService tokenService) {
        this.signUpUseCase = signUpUseCase;
        this.signInUseCase = signInUseCase;
        this.tokenService = tokenService;
    }

    @PostMapping("/sign-up")
    public ResponseEntity<?> signUp(@RequestBody @Validated SignUpDTO signUpDTO) {
        signUpUseCase.execute(signUpDTO);
        return ResponseEntity.ok().body("Usuário registrado com sucesso");
    }

    @PostMapping("/sign-in")
    public ResponseEntity<?> signIn(@RequestBody @Validated SignInDTO signInDTO) {
        String token = signInUseCase.execute(signInDTO);
        if (token != null) {
            return ResponseEntity.ok().body(token);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @PostMapping("/validate-token")
    public ResponseEntity<?> validateToken(@RequestBody @Validated ValidateTokenDTO validateTokenDTO) {
        try {
            PayloadToken payloadToken = tokenService.validateToken(validateTokenDTO.token());
            return ResponseEntity.ok().body(payloadToken);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}