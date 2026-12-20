package com.freelancer.platform.security;

import com.freelancer.platform.model.Account;
import com.freelancer.platform.model.Role;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;

/** The logged-in account, kept in the session. Spring erases the password hash after login. */
public class AccountPrincipal extends User {

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String name;
    private final Role role;

    public AccountPrincipal(Account account) {
        super(account.getEmail(), account.getPasswordHash(),
                List.of(new SimpleGrantedAuthority("ROLE_" + account.getRole())));
        this.id = account.getId();
        this.name = account.getName();
        this.role = account.getRole();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }
}
