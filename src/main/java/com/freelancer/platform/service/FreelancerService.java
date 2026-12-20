package com.freelancer.platform.service;

import com.freelancer.platform.dto.FreelancerResponse;
import com.freelancer.platform.dto.PageResponse;
import com.freelancer.platform.exception.NotFoundException;
import com.freelancer.platform.repository.FreelancerProfileRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class FreelancerService {

    private static final Sort MOST_EXPERIENCED_FIRST =
            Sort.by(Sort.Order.desc("yearsOfExperience"), Sort.Order.asc("id"));

    private final FreelancerProfileRepository profiles;

    public FreelancerService(FreelancerProfileRepository profiles) {
        this.profiles = profiles;
    }

    public PageResponse<FreelancerResponse> search(String skill, int minExperience, int page, int size) {
        String term = skill.trim().toLowerCase(Locale.ROOT);
        return PageResponse.from(
                profiles.search(term, minExperience, PageRequest.of(page, size, MOST_EXPERIENCED_FIRST)),
                FreelancerResponse::from);
    }

    public FreelancerResponse getById(Long id) {
        return profiles.findById(id)
                .map(FreelancerResponse::from)
                .orElseThrow(() -> new NotFoundException("Freelancer not found."));
    }
}
