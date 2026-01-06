package com.vivek.Treading_Backend.service.impl;

import com.vivek.Treading_Backend.domain.USER_ROLE;
import com.vivek.Treading_Backend.model.User;
import com.vivek.Treading_Backend.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class AdminInitialization implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initializeAdminUser();
    }
    private void initializeAdminUser(){
        String email = "viva.seller4949@gmail.com";
        if(userRepository.findByEmail(email)==null){
            String password = "Vivekjha@80025";
            String fullName = "Vivek Kr. Jha";
            User user = new User();
            user.setEmail(email);
            user.setFullName(fullName);
            user.setPassword(passwordEncoder.encode(password));
            user.setRole(USER_ROLE.ROLE_ADMIN);
            userRepository.save(user);
        }
    }
}
