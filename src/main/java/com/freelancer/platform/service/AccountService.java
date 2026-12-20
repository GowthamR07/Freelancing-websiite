package com.freelancer.platform.service;

import com.freelancer.platform.dto.AccountResponse;
import com.freelancer.platform.dto.RegisterClientRequest;
import com.freelancer.platform.dto.RegisterFreelancerRequest;
import com.freelancer.platform.dto.SkillRequest;
import com.freelancer.platform.exception.ConflictException;
import com.freelancer.platform.exception.InvalidRequestException;
import com.freelancer.platform.model.Account;
import com.freelancer.platform.model.FreelancerProfile;
import com.freelancer.platform.model.Role;
import com.freelancer.platform.model.Skill;
import com.freelancer.platform.repository.AccountRepository;
import com.freelancer.platform.repository.FreelancerProfileRepository;
import com.freelancer.platform.repository.SkillRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);
    private static final int BCRYPT_MAX_BYTES = 72;

    private final AccountRepository accounts;
    private final FreelancerProfileRepository profiles;
    private final SkillRepository skills;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AccountRepository accounts, FreelancerProfileRepository profiles,
                          SkillRepository skills, PasswordEncoder passwordEncoder) {
        this.accounts = accounts;
        this.profiles = profiles;
        this.skills = skills;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AccountResponse registerClient(RegisterClientRequest request) {
        Account account = createAccount(request.name(), request.email(), request.password(),
                request.phone(), Role.CLIENT);
        return AccountResponse.from(account);
    }

    /** One transaction: if any skill fails, the account and profile are rolled back too. */
    @Transactional
    public AccountResponse registerFreelancer(RegisterFreelancerRequest request) {
        Account account = createAccount(request.name(), request.email(), request.password(),
                request.phone(), Role.FREELANCER);
        FreelancerProfile profile = new FreelancerProfile(account, request.bio(),
                request.yearsOfExperience(), request.hourlyRate());

        Set<String> seen = new HashSet<>();
        for (SkillRequest item : request.skills()) {
            String name = item.name().trim();
            if (!seen.add(name.toLowerCase(Locale.ROOT))) {
                throw new InvalidRequestException("Skill listed twice: " + name);
            }
            Skill skill = skills.findByNameIgnoreCase(name).orElseGet(() -> skills.save(new Skill(name)));
            profile.addSkill(skill, item.level());
        }
        profiles.save(profile);
        return AccountResponse.from(account);
    }

    public static String normaliseEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private Account createAccount(String name, String email, String password, String phone, Role role) {
        String normalisedEmail = normaliseEmail(email);
        if (accounts.existsByEmail(normalisedEmail)) {
            throw new ConflictException("Email already registered.");
        }
        // BCrypt works on bytes, and one non-English character can take several.
        if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new InvalidRequestException("Password is too long.");
        }
        Account account = accounts.save(new Account(name.trim(), normalisedEmail,
                passwordEncoder.encode(password), phone.trim(), role));
        log.info("Registered {} account {}", role, account.getId());
        return account;
    }
}
