package com.freelancer.platform.controller;

import com.freelancer.platform.dto.AccountResponse;
import com.freelancer.platform.dto.FreelancerResponse;
import com.freelancer.platform.dto.PageResponse;
import com.freelancer.platform.dto.RegisterFreelancerRequest;
import com.freelancer.platform.service.AccountService;
import com.freelancer.platform.service.FreelancerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/freelancers")
public class FreelancerController {

    private final AccountService accountService;
    private final FreelancerService freelancerService;

    public FreelancerController(AccountService accountService, FreelancerService freelancerService) {
        this.accountService = accountService;
        this.freelancerService = freelancerService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse register(@Valid @RequestBody RegisterFreelancerRequest request) {
        return accountService.registerFreelancer(request);
    }

    @GetMapping
    public PageResponse<FreelancerResponse> search(
            @RequestParam(defaultValue = "") String skill,
            @RequestParam(defaultValue = "0") @Min(0) int minExperience,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size) {
        return freelancerService.search(skill, minExperience, page, size);
    }

    @GetMapping("/{id}")
    public FreelancerResponse getById(@PathVariable Long id) {
        return freelancerService.getById(id);
    }
}
