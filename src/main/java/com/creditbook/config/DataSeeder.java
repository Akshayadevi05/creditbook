
package com.creditbook.config;

import com.creditbook.entity.Branch;
import com.creditbook.entity.Role;
import com.creditbook.entity.User;

import com.creditbook.repository.BranchRepository;
import com.creditbook.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final BranchRepository branchRepo;
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.owner.name}")
    private String ownerName;

    @Value("${app.owner.email}")
    private String ownerEmail;

    @Value("${app.owner.password}")
    private String ownerPassword;

    @Override
    public void run(String... args) {

        // Create default branch
        if (branchRepo.count() == 0) {

            Branch b = new Branch();

            b.setName("Main Branch");
            b.setAddress("Main Road");

            branchRepo.save(b);
        }

        // Create first owner only once
        if (!userRepo.existsByRole(Role.OWNER)) {

            User owner = new User();

            owner.setName(ownerName);
            owner.setEmail(ownerEmail.trim().toLowerCase());
            owner.setPasswordHash(
                    passwordEncoder.encode(ownerPassword));

            owner.setRole(Role.OWNER);

            userRepo.save(owner);
        }
    }
}
