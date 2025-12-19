package com.example.bankcards.bank_restmain.service;

import com.example.bankcards.bank_restmain.entity.Role;
import com.example.bankcards.bank_restmain.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoleService {
    private final RoleRepository roleRepository;

    public Role getUserRole() {
        return roleRepository.findByName("ROLE_USER").get();
    }

}
