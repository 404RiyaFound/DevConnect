
package com.example.devconnect.dto.project;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.example.devconnect.model.Project;
import com.example.devconnect.model.ProjectMember;

public class ProjectResponseDTO {

    private Long projectId;
    private String projectTitle;
    private String description;
    private Long ownerId;
    private String ownerName;
    private String githubUrl;
    private List<String> techStack = new ArrayList<>();
    private List<Long> memberIds = new ArrayList<>();
    private LocalDateTime createdAt;

    public ProjectResponseDTO() {
    }

    // Convert Project entity into ProjectResponseDTO
    public static ProjectResponseDTO from(Project project) {

        ProjectResponseDTO dto = new ProjectResponseDTO();

        dto.setProjectId(project.getProjectId());
        dto.setProjectTitle(project.getProjectTitle());
        dto.setDescription(project.getDescription());
        dto.setGithubUrl(project.getGithubUrl());
        dto.setCreatedAt(project.getCreatedAt());

        if (project.getOwner() != null) {
            dto.setOwnerId(project.getOwner().getDeveloperId());
            dto.setOwnerName(project.getOwner().getName());
        }

        if (project.getTechStack() != null) {
            dto.setTechStack(
                project.getTechStack().stream()
                    .map(skill -> skill.getName())
                    .sorted()
                    .collect(Collectors.toList())
            );
        }

        if (project.getProjectMembers() != null) {
            dto.setMemberIds(
                project.getProjectMembers().stream()
                    .map(ProjectMember::getDeveloper)
                    .filter(developer -> developer != null)
                    .map(developer -> developer.getDeveloperId())
                    .distinct()
                    .collect(Collectors.toList())
            );
        }

        return dto;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
