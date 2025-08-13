package com.henrynar.inventoryManagementSystem.security;

import com.henrynar.inventoryManagementSystem.entity.User;
import com.henrynar.inventoryManagementSystem.exceptions.NotFoundException;
import com.henrynar.inventoryManagementSystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomDetailsService implements UserDetailsService {


    private final UserRepository userRepository;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("Email del usuario no encontrado"));
        /*User user = userRepository.findByEmail(username).orElseThrow(() -> new NotFoundException("Email del usuario no encontrado"));*/
        return AuthUser.builder()
                .user(user)
                .build();
    }
}
