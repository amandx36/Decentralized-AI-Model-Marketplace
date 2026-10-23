package com.aimarketplace.aimarketplace.controller;

import com.aimarketplace.aimarketplace.dto.response.UserProfileResponse;
import com.aimarketplace.aimarketplace.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UserPrincipal)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        var user = principal.getUser();

        UserProfileResponse response = new UserProfileResponse(
                user.getId(),
                user.getWalletAddress(),
                user.getCreatedAt(),
                user.getModifiedAt(),

                user.isAccountNonLocked(),
                user.getRoles() == null ? java.util.Collections.emptyList() : user.getRoles().stream()
                        .map(role -> role.getName())
                        .collect(Collectors.toList())
        );

        return ResponseEntity.ok(response);
    }
}
