package com.example.campusplacement.repository;

import com.example.campusplacement.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByApplicationIdOrderByScheduledAtAsc(Long applicationId);
    List<Interview> findByApplicationStudentIdOrderByScheduledAtAsc(Long studentId);
    List<Interview> findByApplicationDriveCompanyIdOrderByScheduledAtAsc(Long companyId);
    List<Interview> findByApplicationDriveIdOrderByScheduledAtAsc(Long driveId);
    List<Interview> findAllByOrderByScheduledAtAsc();
    List<Interview> findByScheduledAtAfterOrderByScheduledAtAsc(LocalDateTime dateTime);
    long countByScheduledAtAfter(LocalDateTime dateTime);
}
