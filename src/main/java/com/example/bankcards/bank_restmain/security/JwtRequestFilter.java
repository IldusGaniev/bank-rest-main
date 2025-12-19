package com.example.bankcards.bank_restmain.security;

import com.example.bankcards.bank_restmain.entity.User;
import com.example.bankcards.bank_restmain.exception.BadRequestException;
import com.example.bankcards.bank_restmain.util.JwtTokenUtils;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtRequestFilter extends OncePerRequestFilter {

    private final JwtTokenUtils jwtTokenUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        String username = null;
        String email = null;
        Long id = null;
        String jwt = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            try {
                username = jwtTokenUtils.getUsernameFromToken(jwt);
                email = jwtTokenUtils.getEmailFromToken(jwt);
                id = jwtTokenUtils.getIDFromToken(jwt);
            }catch (ExpiredJwtException e) {
                throw new BadRequestException("Срок действия токена истек");
            } catch (Exception e) {
                throw new BadRequestException("Не валидный токен");
            }
        }
        if (id != null && email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            User user = new User();
            user.setEmail(email);
            user.setUsername(username);
            user.setId(id);
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    user,
                    null,
                    jwtTokenUtils.getRolesFromToken(jwt).stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication );
        }
        filterChain.doFilter(request, response);
    }
}
