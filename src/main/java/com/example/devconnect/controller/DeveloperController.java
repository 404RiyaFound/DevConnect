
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

import com.example.devconnect.dto.developer.CreateDeveloperRequestDTO;
import com.example.devconnect.dto.developer.DeveloperResponseDTO;
import com.example.devconnect.dto.developer.PatchDeveloperRequestDTO;
import com.example.devconnect.dto.developer.UpdateDeveloperRequestDTO;
import com.example.devconnect.service.DeveloperService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    // 1. Get all developers
    @GetMapping
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopers() {

        List<DeveloperResponseDTO> developers =
                developerService.getAllDevelopers();

        return ResponseEntity.ok(developers);
    }

    // 2. Get developer by ID
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperById(
            @PathVariable Long id) {

        return developerService.getDeveloperById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // 3. Search developers by skill
    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponseDTO>> getDeveloperBySkill(
            @RequestParam String skill) {

        List<DeveloperResponseDTO> developers =
                developerService.getDevelopersBySkill(skill);

        return ResponseEntity.ok(developers);
    }

    // 4. Create developer
    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> createDeveloper(
            @Valid @RequestBody CreateDeveloperRequestDTO request) {

        DeveloperResponseDTO response =
                developerService.createDeveloper(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 5. Replace developer (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDeveloperRequestDTO request) {

        DeveloperResponseDTO response =
                developerService.updateDeveloper(id, request);

        return ResponseEntity.ok(response);
    }

    // 6. Partially update developer (PATCH)
    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> patchDeveloper(
            @PathVariable Long id,
            @RequestBody PatchDeveloperRequestDTO request) {

        DeveloperResponseDTO response =
                developerService.patchDeveloper(id, request);

        return ResponseEntity.ok(response);
    }

    // 7. Delete developer
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDeveloper(
            @PathVariable Long id) {

        developerService.deleteDeveloper(id);

        return ResponseEntity.noContent().build();
    }
}
