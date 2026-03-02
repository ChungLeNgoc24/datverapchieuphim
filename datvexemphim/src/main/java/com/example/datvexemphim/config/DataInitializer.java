package com.example.datvexemphim.config;

import com.example.datvexemphim.entity.Role;
import com.example.datvexemphim.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initRoles(RoleRepository roleRepo) {
        return args -> {
            if (roleRepo.count() == 0) {
                // Ép ID để chắc chắn CUSTOMER luôn là 3
                roleRepo.save(Role.builder().id(1).name("ADMIN").isDelete(false).build());
                roleRepo.save(Role.builder().id(2).name("STAFF").isDelete(false).build());
                roleRepo.save(Role.builder().id(3).name("CUSTOMER").isDelete(false).build());
            }
        };
    }
}