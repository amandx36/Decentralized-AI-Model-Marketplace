package com.aimarketplace.aimarketplace.config;

import com.aimarketplace.aimarketplace.entity.Role;
import com.aimarketplace.aimarketplace.enums.ERole;
import com.aimarketplace.aimarketplace.repository.RoleRepository;
import com.aimarketplace.aimarketplace.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RoleSeeder implements CommandLineRunner {

    private final RoleRepository roles;
    private final UserRepository users;
    private final String adminWallet;

    public RoleSeeder(RoleRepository roles,
                      UserRepository users,
                      @Value("${app.admin-wallet:}") String adminWallet) {
        this.roles = roles;
        this.users = users;
        this.adminWallet = adminWallet;
    }

    @Override
    public void run(String... args) {
        // Roles DB mein nahi hain to banao
        roles.findByName(ERole.ROLE_USER)
             .orElseGet(() -> roles.save(new Role(ERole.ROLE_USER, "User")));
        Role admin = roles.findByName(ERole.ROLE_ADMIN)
             .orElseGet(() -> roles.save(new Role(ERole.ROLE_ADMIN, "Admin")));

        if (adminWallet.isBlank()) return;

        // Admin wallet wale user ko ROLE_ADMIN do
        users.findByWalletAddress(adminWallet).ifPresent(user -> {
            if (!user.hasRole(ERole.ROLE_ADMIN)) {
                user.addRole(admin);
                users.save(user);
            }
        });
    }
}