package com.example.campusplacement.repository;

import com.example.campusplacement.entity.ApprovalStatus;
import com.example.campusplacement.entity.Recruiter;
import com.example.campusplacement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RecruiterRepository extends JpaRepository<Recruiter, Long> {
    Optional<Recruiter> findByUser(User user);
    Optional<Recruiter> findByUserId(Long userId);
    List<Recruiter> findByApprovalStatusOrderByCreatedAtDesc(ApprovalStatus status);
    List<Recruiter> findAllByOrderByCreatedAtDesc();
    List<Recruiter> findByCompanyId(Long companyId);
    long countByApprovalStatus(ApprovalStatus status);
}
