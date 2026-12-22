package com.example.campusplacement.repository;

import com.example.campusplacement.entity.Application;
import com.example.campusplacement.entity.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByStudentIdOrderByAppliedAtDesc(Long studentId);
    List<Application> findByDriveIdOrderByAppliedAtDesc(Long driveId);
    List<Application> findByDriveCompanyIdOrderByAppliedAtDesc(Long companyId);
    List<Application> findAllByOrderByAppliedAtDesc();
    Optional<Application> findByDriveIdAndStudentId(Long driveId, Long studentId);
    boolean existsByDriveIdAndStudentId(Long driveId, Long studentId);
    long countByDriveId(Long driveId);
    long countByStudentId(Long studentId);
    long countByStatus(ApplicationStatus status);
    long countByDriveCompanyId(Long companyId);
    List<Application> findByStatusOrderByUpdatedAtDesc(ApplicationStatus status);
}
