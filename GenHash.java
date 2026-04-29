package com.vapeshop;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.vapeshop.entity.Admin;
import com.vapeshop.repository.AdminRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class GenHash implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(GenHash.class, args);
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    public void run(String... args) throws Exception {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode("admin");
        System.out.println("BCrypt hash for 'admin': " + hash);
        
        // Create and save admin
        Admin admin = new Admin();
        admin.setUsername("admin");
        admin.setPasswordHash(hash);
        admin.setName("Administrator");
        admin.setEmail("admin@vapeshop.com");
        
        AdminRepository repo = applicationContext.getBean(AdminRepository.class);
        try {
            repo.save(admin);
            System.out.println("Admin created successfully!");
        } catch (Exception e) {
            System.out.println("Admin may already exist: " + e.getMessage());
        }
        
        System.exit(0);
    }
}
