package com.freelancer.platform.dto;

import com.freelancer.platform.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Fields a client may send when registering. There is no id, so an existing user cannot be overwritten. */
public record RegisterUserRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 255, message = "Name must be at most 255 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email should be valid")
        @Size(max = 255, message = "Email must be at most 255 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(max = 255, message = "Password must be at most 255 characters")
        String password,

        @NotBlank(message = "Phone is required")
        @Size(max = 255, message = "Phone must be at most 255 characters")
        String phone) {

    public User toEntity() {
        return new User(name, email, password, phone);
    }

    /** A record prints every field by default, which could put the password in a log. */
    @Override
    public String toString() {
        return "RegisterUserRequest[name=" + name + ", email=" + email + ", password=***]";
    }
}
