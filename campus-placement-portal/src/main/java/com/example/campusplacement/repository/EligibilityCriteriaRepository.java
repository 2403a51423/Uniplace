package com.example.campusplacement.repository;

import com.example.campusplacement.entity.EligibilityCriteria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EligibilityCriteriaRepository extends JpaRepository<EligibilityCriteria, Long> {
    Optional<EligibilityCriteria> findByDriveId(Long driveId);
}
