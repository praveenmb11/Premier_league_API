package com.example.premierclone.premierclone.config;

import java.util.Optional;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.example.premierclone.premierclone.model.Role;
import com.example.premierclone.premierclone.model.User;
import com.example.premierclone.premierclone.repository.RoleRepository;
import com.example.premierclone.premierclone.repository.UserRepository;

@Component
public class DataInitializer {

    private final RoleRepository roleRepo;
    private final UserRepository userRepo;

    public DataInitializer(RoleRepository roleRepo, UserRepository userRepo) {
        this.roleRepo = roleRepo;
        this.userRepo = userRepo;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void init() {
        Optional<Role> rUser = roleRepo.findByName("ROLE_USER");
        if (rUser.isEmpty()) roleRepo.save(new Role("ROLE_USER"));

        Optional<Role> rAdmin = roleRepo.findByName("ROLE_ADMIN");
        if (rAdmin.isEmpty()) roleRepo.save(new Role("ROLE_ADMIN"));

        // Create default admin (OTP login, so we create user and assign admin role)
        String adminEmail = "admin@premierclone.local";
        if (!userRepo.existsByEmail(adminEmail)) {
            User u = new User();
            u.setEmail(adminEmail);
            Role adminRole = roleRepo.findByName("ROLE_ADMIN").orElseThrow();
            u.getRoles().add(adminRole);
            userRepo.save(u);
            System.out.println("Created admin user: " + adminEmail + " (login via OTP)");
        }
    }
}
