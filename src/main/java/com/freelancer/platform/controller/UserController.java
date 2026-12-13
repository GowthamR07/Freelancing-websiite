package com.freelancer.platform.controller;

import com.freelancer.platform.dto.RegisterUserRequest;
import com.freelancer.platform.dto.UserResponse;
import com.freelancer.platform.model.User;
import com.freelancer.platform.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterUserRequest request) {
        try {
            User savedUser = userService.registerUser(request.toEntity());
            return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.from(savedUser));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
            .map(user -> ResponseEntity.ok(UserResponse.from(user)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(toResponses(userService.getAllUsers()));
    }

    private static List<UserResponse> toResponses(List<User> users) {
        return users.stream().map(UserResponse::from).toList();
    }
}
