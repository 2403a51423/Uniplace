package com.example.campusplacement.repository;

import com.example.campusplacement.entity.PlacementOfficer;
import com.example.campusplacement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlacementOfficerRepository extends JpaRepository<PlacementOfficer, Long> {
    Optional<PlacementOfficer> findByUser(User user);
    Optional<PlacementOfficer> findByUserId(Long userId);
    boolean existsByEmployeeIdIgnoreCase(String employeeId);
}
