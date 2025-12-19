package com.example.bankcards.bank_restmain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserToReturn {
    private Long id;
    private String username;
    private String surname;
    private String email;
    private String token;
}
