
package com.example.devconnect.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.devconnect.model.Skill;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    // Find an existing skill by its name
    Optional<Skill> findByNameIgnoreCase(String name);

    // Check whether a skill with this name already exists
    boolean existsByNameIgnoreCase(String name);
}
