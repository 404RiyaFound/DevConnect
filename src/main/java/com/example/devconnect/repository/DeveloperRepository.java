
package com.example.devconnect.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.devconnect.model.Developer;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // Find developer using email
    Optional<Developer> findByEmail(String email);

    // Check whether email OR phone number already exists
    boolean existsByEmailOrPhoneNumber(String email, String phoneNumber);

    // Check whether email AND phone number already exist together
    boolean existsByEmailAndPhoneNumber(String email, String phoneNumber);

    boolean existsByEmailAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    // Find developers by skill name (case-insensitive)
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> findDistinctBySkillName(@Param("skillName") String skillName);
}
