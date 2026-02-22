package com.skillconnect.service;

import com.skillconnect.dto.WorkerDto;
import com.skillconnect.entity.User;
import com.skillconnect.entity.WorkerProfile;
import com.skillconnect.enums.SkillCategory;
import com.skillconnect.exception.ResourceAlreadyExistsException;
import com.skillconnect.exception.ResourceNotFoundException;
import com.skillconnect.repository.UserRepository;
import com.skillconnect.repository.WorkerProfileRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkerService {

    private final WorkerProfileRepository workerProfileRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public WorkerService(WorkerProfileRepository workerProfileRepository,
                         UserRepository userRepository, EmailService emailService) {
        this.workerProfileRepository = workerProfileRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    public WorkerDto.ProfileResponse createProfile(WorkerDto.ProfileRequest request, String email) {
        User user = getUserByEmail(email);

        if (workerProfileRepository.findByUserId(user.getId()).isPresent()) {
            throw new ResourceAlreadyExistsException("Worker profile already exists for this user");
        }

        WorkerProfile profile = WorkerProfile.builder()
                .user(user)
                .skillCategory(request.getSkillCategory())
                .skillDescription(request.getSkillDescription())
                .experienceYears(request.getExperienceYears())
                .dailyRate(request.getDailyRate())
                .village(request.getVillage())
                .district(request.getDistrict())
                .state(request.getState())
                .pincode(request.getPincode())
                .isVerified(false)
                .isAvailable(true)
                .averageRating(0.0)
                .totalReviews(0)
                .totalJobsCompleted(0)
                .build();

        return mapToResponse(workerProfileRepository.save(profile));
    }

    public WorkerDto.ProfileResponse updateProfile(WorkerDto.ProfileRequest request, String email) {
        User user = getUserByEmail(email);
        WorkerProfile profile = workerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Worker profile not found"));

        profile.setSkillCategory(request.getSkillCategory());
        profile.setSkillDescription(request.getSkillDescription());
        profile.setExperienceYears(request.getExperienceYears());
        profile.setDailyRate(request.getDailyRate());
        profile.setVillage(request.getVillage());
        profile.setDistrict(request.getDistrict());
        profile.setState(request.getState());
        profile.setPincode(request.getPincode());

        return mapToResponse(workerProfileRepository.save(profile));
    }

    public WorkerDto.ProfileResponse getMyProfile(String email) {
        User user = getUserByEmail(email);
        WorkerProfile profile = workerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Worker profile not found"));
        return mapToResponse(profile);
    }

    public WorkerDto.ProfileResponse getWorkerById(Long workerId) {
        WorkerProfile profile = workerProfileRepository.findById(workerId)
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found with id: " + workerId));
        return mapToResponse(profile);
    }

    public List<WorkerDto.ProfileResponse> searchWorkers(SkillCategory skill, String state,
                                                          String district, BigDecimal minRate,
                                                          BigDecimal maxRate) {
        return workerProfileRepository.searchWorkers(skill, state, district, minRate, maxRate)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public void toggleAvailability(String email) {
        User user = getUserByEmail(email);
        WorkerProfile profile = workerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Worker profile not found"));
        profile.setIsAvailable(!profile.getIsAvailable());
        workerProfileRepository.save(profile);
    }

    // Admin: verify a worker
    public WorkerDto.ProfileResponse verifyWorker(Long workerId) {
        WorkerProfile profile = workerProfileRepository.findById(workerId)
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found with id: " + workerId));
        profile.setIsVerified(true);
        workerProfileRepository.save(profile);

        // Send verification email
        emailService.sendVerificationApprovedEmail(profile.getUser().getEmail(), profile.getUser().getName());

        return mapToResponse(profile);
    }

    public List<WorkerDto.ProfileResponse> getPendingVerifications() {
        return workerProfileRepository.findByIsVerifiedFalse()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public WorkerDto.ProfileResponse mapToResponse(WorkerProfile w) {
        WorkerDto.ProfileResponse r = new WorkerDto.ProfileResponse();
        r.setId(w.getId());
        r.setUserId(w.getUser().getId());
        r.setWorkerName(w.getUser().getName());
        r.setPhone(w.getUser().getPhone());
        r.setSkillCategory(w.getSkillCategory());
        r.setSkillDescription(w.getSkillDescription());
        r.setExperienceYears(w.getExperienceYears());
        r.setDailyRate(w.getDailyRate());
        r.setVillage(w.getVillage());
        r.setDistrict(w.getDistrict());
        r.setState(w.getState());
        r.setPincode(w.getPincode());
        r.setIsVerified(w.getIsVerified());
        r.setIsAvailable(w.getIsAvailable());
        r.setAverageRating(w.getAverageRating());
        r.setTotalReviews(w.getTotalReviews());
        r.setTotalJobsCompleted(w.getTotalJobsCompleted());
        return r;
    }
}
