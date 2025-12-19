package com.example.bankcards.bank_restmain.controller;

import com.example.bankcards.bank_restmain.dto.JwtRequest;
import com.example.bankcards.bank_restmain.dto.RegistrationUserDto;
import com.example.bankcards.bank_restmain.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(
        name = "Sing In и Sing Up",
        description = "Регистрация и аутентификация пользователя"
)
public class AuthController {
    private final AuthService authService;


    @PostMapping("/singin")
    @Operation(summary = "Аутентификация пользователя через email и пароль")
    public ResponseEntity<?> createAuthToken(@Parameter(description = "JwtRequest - email и пароль для аутентификации") @RequestBody JwtRequest authRequest) {
        return authService.createAuthToken(authRequest);
    }
    @PostMapping("/singup")
    @Operation(summary = "Регистрация пользователя")
    public ResponseEntity<?> registerNewUser(@Parameter(description = "RegistrationUserDto - данные пользователя для регистрации") @RequestBody RegistrationUserDto newUser) {
        return authService.registerNewUser(newUser);
    }
}
