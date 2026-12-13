package com.freelancer.platform.dto;

import com.freelancer.platform.model.User;

/** Public view of a user. Never add the password or phone number here. */
public record UserResponse(Long id, String name, String email) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
}
