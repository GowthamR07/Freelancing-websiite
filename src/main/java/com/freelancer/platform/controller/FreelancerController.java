package com.freelancer.platform.controller;

import com.freelancer.platform.dto.FreelancerResponse;
import com.freelancer.platform.model.Freelancer;
import com.freelancer.platform.service.FreelancerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/freelancers")
@CrossOrigin(origins = "*")
public class FreelancerController {
    
    private final FreelancerService freelancerService;

    public FreelancerController(FreelancerService freelancerService) {
        this.freelancerService = freelancerService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerFreelancer(@Valid @RequestBody Map<String, Object> request) {
        try {
            Freelancer freelancer = new Freelancer();
            freelancer.setName((String) request.get("name"));
            freelancer.setEmail((String) request.get("email"));
            freelancer.setPassword((String) request.get("password"));
            freelancer.setPhone((String) request.get("phone"));
            freelancer.setBio((String) request.get("bio"));
            
            if (request.get("yearsOfExperience") != null) {
                freelancer.setYearsOfExperience(Integer.parseInt(request.get("yearsOfExperience").toString()));
            }
            
            if (request.get("hourlyRate") != null) {
                freelancer.setHourlyRate(new java.math.BigDecimal(request.get("hourlyRate").toString()));
            }
            
            @SuppressWarnings("unchecked")
            List<String> skillNames = (List<String>) request.get("skillNames");
            @SuppressWarnings("unchecked")
            List<String> proficiencyLevels = (List<String>) request.get("proficiencyLevels");
            
            Freelancer savedFreelancer = freelancerService.registerFreelancer(freelancer, skillNames, proficiencyLevels);
            return ResponseEntity.status(HttpStatus.CREATED).body(FreelancerResponse.from(savedFreelancer));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<FreelancerResponse> getFreelancerById(@PathVariable Long id) {
        return freelancerService.getFreelancerById(id)
            .map(freelancer -> ResponseEntity.ok(FreelancerResponse.from(freelancer)))
            .orElse(ResponseEntity.notFound().build());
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
