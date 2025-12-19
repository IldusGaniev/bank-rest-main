package com.example.bankcards.bank_restmain.service;

import com.example.bankcards.bank_restmain.dto.JwtRequest;
import com.example.bankcards.bank_restmain.dto.JwtResponse;
import com.example.bankcards.bank_restmain.dto.RegistrationUserDto;
import com.example.bankcards.bank_restmain.dto.UserToReturn;
import com.example.bankcards.bank_restmain.entity.User;
import com.example.bankcards.bank_restmain.exception.AppError;
import com.example.bankcards.bank_restmain.exception.BadRequestException;
import com.example.bankcards.bank_restmain.util.JwtTokenUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserService userService;

    private final JwtTokenUtils jwtTokenUtils;

    private final AuthenticationManager authenticationManager;

    public ResponseEntity<?> createAuthToken(JwtRequest authRequest) {
//        System.out.println(authRequest);
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword()));
        } catch (BadCredentialsException e) {
            throw new BadRequestException("Не корректный логин или пароль");
//            return new ResponseEntity<>(new AppError(HttpStatus.UNAUTHORIZED.getReasonPhrase(), "Не корректный логин или пароль"), HttpStatus.UNAUTHORIZED);
        }
        UserDetails userDetails = userService.loadUserByUsername(authRequest.getEmail());
        String token = jwtTokenUtils.generateToken(userDetails);
        return ResponseEntity.ok(new JwtResponse(token));
    }

    public ResponseEntity<?> registerNewUser(RegistrationUserDto newUser) {
        if(!newUser.getPassword().equals(newUser.getConfirmPassword())) {
            return new ResponseEntity<>(new AppError(HttpStatus.BAD_REQUEST.getReasonPhrase(), "Пароли не совпадают"), HttpStatus.BAD_REQUEST);
        }
        if(userService.findByUsername(newUser.getUsername()).isPresent()) {
            return new ResponseEntity<>(new AppError(HttpStatus.BAD_REQUEST.getReasonPhrase(), "Пользователь с указанным именем уже существует"), HttpStatus.BAD_REQUEST);
        }
        User user = userService.createNewUser(newUser);
        UserToReturn userToReturn = new UserToReturn(
                user.getId(),
                user.getUsername(),
                user.getSurname(),
                user.getEmail(),
                ""
        );
        return ResponseEntity.ok(userToReturn);
    }
}
