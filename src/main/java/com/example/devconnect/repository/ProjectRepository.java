
package com.example.devconnect.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.devconnect.model.Project;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Find projects by skill name (case-insensitive)
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findDistinctBySkillName(@Param("skillName") String skillName);

    @Query("""
            SELECT DISTINCT p
            FROM Project p
            LEFT JOIN p.projectMembers pm
            WHERE p.owner.developerId = :developerId
               OR pm.developer.developerId = :developerId
            """)
    List<Project> findAllByDeveloperId(@Param("developerId") Long developerId);

}
