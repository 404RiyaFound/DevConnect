
package com.example.devconnect.service;

import java.util.List;
import java.util.Optional;

import com.example.devconnect.dto.project.CreateProjectRequestDTO;
import com.example.devconnect.dto.project.PatchProjectRequestDTO;
import com.example.devconnect.dto.project.ProjectResponseDTO;
import com.example.devconnect.dto.project.UpdateProjectRequestDTO;

public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    Optional<ProjectResponseDTO> getProjectById(Long projectId);

    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

    ProjectResponseDTO createProject(CreateProjectRequestDTO request);

    ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request);

    ProjectResponseDTO patchProject(Long projectId, PatchProjectRequestDTO request);

    void deleteProject(Long projectId);
}
