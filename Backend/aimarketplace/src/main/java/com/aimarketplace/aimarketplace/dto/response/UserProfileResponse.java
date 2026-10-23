package com.aimarketplace.aimarketplace.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.List;
// profile data for currently logged in user 


@Data
@AllArgsConstructor
public class UserProfileResponse {
    private String id;
    private String walletAddress;
    private Instant createdAt;
    private Instant modifiedAt;
    private boolean accountNonLocked;
    private List<String> roles;
}
