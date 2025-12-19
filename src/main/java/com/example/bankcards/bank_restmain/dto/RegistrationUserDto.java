package com.example.bankcards.bank_restmain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegistrationUserDto {
    private String username;
    private String surname;
    private String password;
    private String confirmPassword;
    private String email;
}
