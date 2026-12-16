
package com.example.devconnect.service.Impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.devconnect.dto.developer.CreateDeveloperRequestDTO;
import com.example.devconnect.dto.developer.DeveloperResponseDTO;
import com.example.devconnect.dto.developer.PatchDeveloperRequestDTO;
import com.example.devconnect.dto.developer.UpdateDeveloperRequestDTO;
import com.example.devconnect.model.Developer;
import com.example.devconnect.model.Skill;
import com.example.devconnect.repository.DeveloperRepository;
import com.example.devconnect.repository.SkillRepository;
import com.example.devconnect.service.DeveloperService;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {

        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    // GET ALL DEVELOPERS
    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {

        return developerRepository.findAll()
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    // GET DEVELOPER BY ID
    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponseDTO> getDeveloperById(Long developerId) {

        return developerRepository.findById(developerId)
                .map(DeveloperResponseDTO::from);
    }

    // GET DEVELOPERS BY SKILL
    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {

        return developerRepository.findDistinctBySkillName(skill)
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    // CREATE DEVELOPER
    @Override
    public DeveloperResponseDTO createDeveloper(
            CreateDeveloperRequestDTO request) {

        if (developerRepository.existsByEmailOrPhoneNumber(
                request.getEmail(),
                request.getPhoneNumber())) {

            throw new IllegalArgumentException(
                    "A developer with this email or phone number already exists");
        }

        Developer developer = new Developer();

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());

        developer.getSkills().addAll(resolveSkills(request.getSkills()));
        developer.setUpdatedAt(LocalDateTime.now());

        Developer savedDeveloper = developerRepository.save(developer);

        return DeveloperResponseDTO.from(savedDeveloper);
    }

    // FULL UPDATE (PUT)
    @Override
    public DeveloperResponseDTO updateDeveloper(
            Long developerId,
            UpdateDeveloperRequestDTO request) {

        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Developer not found with ID: " + developerId));

        checkDuplicateDetails(
                developerId,
                request.getEmail(),
                request.getPhoneNumber());

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());

        // PUT replaces the entire skills list.
        developer.getSkills().clear();
        developer.getSkills().addAll(resolveSkills(request.getSkills()));

        Developer updatedDeveloper = developerRepository.save(developer);

        return DeveloperResponseDTO.from(updatedDeveloper);
    }

    // PARTIAL UPDATE (PATCH)
    @Override
    public DeveloperResponseDTO patchDeveloper(
            Long developerId,
            PatchDeveloperRequestDTO request) {

        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Developer not found with ID: " + developerId));

        // Only update fields that were supplied.
        if (request.getName() != null) {
            developer.setName(request.getName());
        }

        if (request.getEmail() != null) {
            checkDuplicateDetails(
                    developerId,
                    request.getEmail(),
                    null);
            developer.setEmail(request.getEmail());
        }

        if (request.getPhoneNumber() != null) {
            checkDuplicateDetails(
                    developerId,
                    null,
                    request.getPhoneNumber());
            developer.setPhoneNumber(request.getPhoneNumber());
        }

        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }

        if (request.getGithubUrl() != null) {
            developer.setGitHubURL(request.getGithubUrl());
        }

        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }

        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }

        // A supplied empty list clears all skills.
        // An omitted/null list leaves existing skills unchanged.
        if (request.getSkills() != null) {
            developer.getSkills().clear();
            developer.getSkills().addAll(resolveSkills(request.getSkills()));
        }

        Developer updatedDeveloper = developerRepository.save(developer);

        return DeveloperResponseDTO.from(updatedDeveloper);
    }

    // DELETE DEVELOPER
    @Override
    public void deleteDeveloper(Long developerId) {

        if (!developerRepository.existsById(developerId)) {
            throw new IllegalArgumentException(
                    "Developer not found with ID: " + developerId);
        }

        developerRepository.deleteById(developerId);
    }

    // CHECK DUPLICATE EMAIL AND PHONE DURING UPDATE
    private void checkDuplicateDetails(
            Long developerId,
            String email,
            String phoneNumber) {

        if (email != null &&
                developerRepository.existsByEmailAndDeveloperIdNot(
                        email, developerId)) {

            throw new IllegalArgumentException(
                    "Email is already used by another developer");
        }

        if (phoneNumber != null &&
                developerRepository.existsByPhoneNumberAndDeveloperIdNot(
                        phoneNumber, developerId)) {

            throw new IllegalArgumentException(
                    "Phone number is already used by another developer");
        }
    }

    // FIND EXISTING SKILLS OR CREATE NEW ONES
    private List<Skill> resolveSkills(List<String> skillNames) {

        List<Skill> skills = new ArrayList<>();

        if (skillNames == null) {
            return skills;
        }

        for (String skillName : skillNames) {

            if (skillName == null || skillName.isBlank()) {
                continue;
            }

            Optional<Skill> existingSkill =
                    skillRepository.findByNameIgnoreCase(skillName.trim());

            Skill skill = existingSkill.orElseGet(() ->
                    skillRepository.save(
                            new Skill(skillName.trim(), "Uncategorized")
                    )
            );

            if (skills.stream().noneMatch(
                    existing -> existing.getId().equals(skill.getId()))) {

                skills.add(skill);
            }
        }

        return skills;
    }
}
