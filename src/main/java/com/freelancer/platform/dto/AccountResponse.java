package com.freelancer.platform.dto;

import com.freelancer.platform.model.Account;
import com.freelancer.platform.model.Role;

public record AccountResponse(
        Long id,
        String name,
        String email,
        Role role) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(account.getId(), account.getName(), account.getEmail(), account.getRole());
    }
}
