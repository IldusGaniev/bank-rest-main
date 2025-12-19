package com.example.bankcards.bank_restmain.service;

import com.example.bankcards.bank_restmain.dto.RegistrationUserDto;
import com.example.bankcards.bank_restmain.entity.User;
import com.example.bankcards.bank_restmain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//        User user = findByUsername(username).orElseThrow(() -> new UsernameNotFoundException(
//                String.format("Пользователь с именем %s не найден", username)
//        ));
        User user = findByEmail(username).orElseThrow(() -> new UsernameNotFoundException(
                String.format("Пользователь с почтой %s не найден", username)
        ));
        return user;
    }

    public User createNewUser(RegistrationUserDto userDTO) {
        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setSurname(userDTO.getSurname());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setEmail(userDTO.getEmail());
        user.setRoles(List.of(roleService.getUserRole()));
        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.getAllUsers().orElse(null);
    }

    public User getUserById(Long id) {
        return userRepository.findUserByIdEquals(id).orElse(null);
    }


}
