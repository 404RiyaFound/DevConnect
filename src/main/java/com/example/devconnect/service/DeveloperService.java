
package com.example.devconnect.service;

import java.util.List;
import java.util.Optional;

import com.example.devconnect.dto.developer.CreateDeveloperRequestDTO;
import com.example.devconnect.dto.developer.DeveloperResponseDTO;
import com.example.devconnect.dto.developer.PatchDeveloperRequestDTO;
import com.example.devconnect.dto.developer.UpdateDeveloperRequestDTO;

public interface DeveloperService {

    List<DeveloperResponseDTO> getAllDevelopers();

    Optional<DeveloperResponseDTO> getDeveloperById(Long developerId);

    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    DeveloperResponseDTO createDeveloper(
            CreateDeveloperRequestDTO request);

    DeveloperResponseDTO updateDeveloper(
            Long developerId,
            UpdateDeveloperRequestDTO request);

    DeveloperResponseDTO patchDeveloper(
            Long developerId,
            PatchDeveloperRequestDTO request);

    void deleteDeveloper(Long developerId);
}
