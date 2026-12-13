package com.freelancer.platform.controller;

import com.freelancer.platform.dto.FreelancerResponse;
import com.freelancer.platform.dto.RegisterFreelancerRequest;
import com.freelancer.platform.exception.ResourceNotFoundException;
import com.freelancer.platform.model.Freelancer;
import com.freelancer.platform.service.FreelancerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/freelancers")
@CrossOrigin(origins = "*")
public class FreelancerController {
    
    private final FreelancerService freelancerService;

    public FreelancerController(FreelancerService freelancerService) {
        this.freelancerService = freelancerService;
    }

    @PostMapping("/register")
    public ResponseEntity<FreelancerResponse> registerFreelancer(@Valid @RequestBody RegisterFreelancerRequest request) {
        Freelancer savedFreelancer = freelancerService.registerFreelancer(
            request.toEntity(), request.skillNames(), request.proficiencyLevels());
        return ResponseEntity.status(HttpStatus.CREATED).body(FreelancerResponse.from(savedFreelancer));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<FreelancerResponse> getFreelancerById(@PathVariable Long id) {
        return freelancerService.getFreelancerById(id)
            .map(freelancer -> ResponseEntity.ok(FreelancerResponse.from(freelancer)))
            .orElseThrow(() -> new ResourceNotFoundException("Freelancer not found"));
    }
    
    @GetMapping
    public ResponseEntity<List<FreelancerResponse>> searchFreelancers(
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) Integer minExperience) {
        List<Freelancer> freelancers = freelancerService.searchFreelancers(skill, minExperience);
        return ResponseEntity.ok(toResponses(freelancers));
    }
    
    @GetMapping("/all")
    public ResponseEntity<List<FreelancerResponse>> getAllFreelancers() {
        return ResponseEntity.ok(toResponses(freelancerService.getAllFreelancers()));
    }

    private static List<FreelancerResponse> toResponses(List<Freelancer> freelancers) {
        return freelancers.stream().map(FreelancerResponse::from).toList();
    }
}
