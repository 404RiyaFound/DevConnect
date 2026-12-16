
package com.example.devconnect.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.devconnect.dto.project.CreateProjectRequestDTO;
import com.example.devconnect.dto.project.PatchProjectRequestDTO;
import com.example.devconnect.dto.project.ProjectResponseDTO;
import com.example.devconnect.dto.project.UpdateProjectRequestDTO;
import com.example.devconnect.service.ProjectService;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // 1. Get all projects
    @GetMapping
    public ResponseEntity<List<ProjectResponseDTO>> getAllProjects() {

        List<ProjectResponseDTO> projects =
                projectService.getAllProjects();

        return ResponseEntity.ok(projects);
    }

    // 2. Get project by ID
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> getProjectById(
            @PathVariable Long id) {

        return projectService.getProjectById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // 3. Search projects by skill
    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsBySkill(
            @RequestParam String skill) {

        List<ProjectResponseDTO> projects =
                projectService.getProjectsBySkill(skill);

        return ResponseEntity.ok(projects);
    }

    // 4. Get projects associated with a developer
    @GetMapping("/developers/{id}")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsByDeveloperId(
            @PathVariable Long id) {

        List<ProjectResponseDTO> projects =
                projectService.getProjectsByDeveloperId(id);

        return ResponseEntity.ok(projects);
    }

    // 5. Create project
    @PostMapping
    public ResponseEntity<ProjectResponseDTO> createProject(
            @RequestBody CreateProjectRequestDTO request) {

        ProjectResponseDTO response =
                projectService.createProject(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 6. Replace project (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> replaceProject(
            @PathVariable Long id,
            @RequestBody UpdateProjectRequestDTO request) {

        ProjectResponseDTO response =
                projectService.replaceProject(id, request);

        return ResponseEntity.ok(response);
    }

    // 7. Partially update project (PATCH)
    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> patchProject(
            @PathVariable Long id,
            @RequestBody PatchProjectRequestDTO request) {

        ProjectResponseDTO response =
                projectService.patchProject(id, request);

        return ResponseEntity.ok(response);
    }

    // 8. Delete project
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(
            @PathVariable Long id) {

        projectService.deleteProject(id);

        return ResponseEntity.noContent().build();
    }
}
