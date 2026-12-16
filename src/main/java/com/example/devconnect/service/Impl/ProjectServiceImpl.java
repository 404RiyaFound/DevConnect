
package com.example.devconnect.service.Impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.devconnect.dto.project.CreateProjectRequestDTO;
import com.example.devconnect.dto.project.PatchProjectRequestDTO;
import com.example.devconnect.dto.project.ProjectResponseDTO;
import com.example.devconnect.dto.project.UpdateProjectRequestDTO;
import com.example.devconnect.model.Developer;
import com.example.devconnect.model.Project;
import com.example.devconnect.model.ProjectMember;
import com.example.devconnect.model.ProjectMemberRole;
import com.example.devconnect.model.Skill;
import com.example.devconnect.repository.DeveloperRepository;
import com.example.devconnect.repository.ProjectRepository;
import com.example.devconnect.repository.SkillRepository;
import com.example.devconnect.service.ProjectService;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {

        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    // 1. Get all projects
    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {

        return projectRepository.findAll()
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    // 2. Get project by ID
    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponseDTO> getProjectById(Long projectId) {

        return projectRepository.findById(projectId)
                .map(ProjectResponseDTO::from);
    }

    // 3. Get projects by skill
    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {

        return projectRepository.findDistinctBySkillName(skill)
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    // 4. Get projects owned by or joined by a developer
    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {

        return projectRepository.findAllByDeveloperId(developerId)
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    // 5. Create a project
    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {

        if (request == null) {
            throw new IllegalArgumentException("Project request cannot be null");
        }

        Developer owner = findDeveloper(request.getOwnerId());

        Project project = new Project();

        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setOwner(owner);

        project.getTechStack().addAll(
                resolveSkills(request.getTechStack()));

        // Save first to generate the project ID.
        Project savedProject = projectRepository.save(project);

        // Add members after the project has been saved.
        replaceMembers(savedProject, request.getMemberIds());

        savedProject = projectRepository.save(savedProject);

        return ProjectResponseDTO.from(savedProject);
    }

    // 6. Replace an entire project (PUT)
    @Override
    public ProjectResponseDTO replaceProject(
            Long projectId,
            UpdateProjectRequestDTO request) {

        if (request == null) {
            throw new IllegalArgumentException("Project request cannot be null");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Project not found with ID: " + projectId));

        Developer owner = findDeveloper(request.getOwnerId());

        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setOwner(owner);

        // Replace the complete skill list.
        project.getTechStack().clear();
        project.getTechStack().addAll(
                resolveSkills(request.getTechStack()));

        // Replace the complete member list.
        replaceMembers(project, request.getMemberIds());

        Project updatedProject = projectRepository.save(project);

        return ProjectResponseDTO.from(updatedProject);
    }

    // 7. Partially update a project (PATCH)
    @Override
    public ProjectResponseDTO patchProject(
            Long projectId,
            PatchProjectRequestDTO request) {

        if (request == null) {
            throw new IllegalArgumentException("Patch request cannot be null");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Project not found with ID: " + projectId));

        if (request.getProjectTitle() != null) {
            project.setProjectTitle(request.getProjectTitle());
        }

        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }

        if (request.getGithubUrl() != null) {
            project.setGithubUrl(request.getGithubUrl());
        }

        if (request.getOwnerId() != null) {
            project.setOwner(findDeveloper(request.getOwnerId()));
        }

        if (request.getTechStack() != null) {
            project.getTechStack().clear();
            project.getTechStack().addAll(
                    resolveSkills(request.getTechStack()));
        }

        if (request.getMemberIds() != null) {
            replaceMembers(project, request.getMemberIds());
        }

        Project updatedProject = projectRepository.save(project);

        return ProjectResponseDTO.from(updatedProject);
    }

    // 8. Delete a project
    @Override
    public void deleteProject(Long projectId) {

        if (!projectRepository.existsById(projectId)) {
            throw new IllegalArgumentException(
                    "Project not found with ID: " + projectId);
        }

        projectRepository.deleteById(projectId);
    }

    // Find developer using ID
    private Developer findDeveloper(Long developerId) {

        if (developerId == null) {
            throw new IllegalArgumentException("Owner ID cannot be null");
        }

        return developerRepository.findById(developerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Developer not found with ID: " + developerId));
    }

    // Find existing skills or create new ones
    private List<Skill> resolveSkills(List<String> skillNames) {

        List<Skill> skills = new ArrayList<>();

        if (skillNames == null) {
            return skills;
        }

        Set<String> addedNames = new HashSet<>();

        for (String skillName : skillNames) {

            if (skillName == null || skillName.isBlank()) {
                continue;
            }

            String cleanedName = skillName.trim();

            if (!addedNames.add(cleanedName.toLowerCase())) {
                continue;
            }

            Optional<Skill> existingSkill =
                    skillRepository.findByNameIgnoreCase(cleanedName);

            Skill skill = existingSkill.orElseGet(() ->
                    skillRepository.save(
                            new Skill(cleanedName, "Uncategorized")));

            skills.add(skill);
        }

        return skills;
    }

    // Replace all project memberships
    private void replaceMembers(Project project, List<Long> memberIds) {

        project.getProjectMembers().clear();

        if (memberIds == null) {
            return;
        }

        Set<Long> addedIds = new HashSet<>();

        for (Long memberId : memberIds) {

            if (memberId == null) {
                continue;
            }

            // Avoid duplicate memberships.
            if (!addedIds.add(memberId)) {
                continue;
            }

            // The owner is already represented by Project.owner.
            if (project.getOwner() != null &&
                    project.getOwner().getDeveloperId().equals(memberId)) {
                continue;
            }

            Developer developer = findDeveloper(memberId);

            ProjectMember member = new ProjectMember(
                    developer,
                    project,
                    ProjectMemberRole.CONTRIBUTOR);

            project.getProjectMembers().add(member);
        }
    }
}
