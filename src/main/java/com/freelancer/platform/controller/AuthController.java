package com.freelancer.platform.controller;

import com.freelancer.platform.dto.AccountResponse;
import com.freelancer.platform.security.AccountPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Login and logout are handled by Spring Security; see SecurityConfig. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** 200 with the account when logged in, 204 when not. */
    @GetMapping("/me")
    public ResponseEntity<AccountResponse> me(@AuthenticationPrincipal AccountPrincipal user) {
        if (user == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(
                new AccountResponse(user.getId(), user.getName(), user.getUsername(), user.getRole()));
    }
}
