package com.example.campusplacement.repository;

import com.example.campusplacement.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findByStudentIdOrderByUploadedAtDesc(Long studentId);
    Optional<Resume> findFirstByStudentIdOrderByUploadedAtDesc(Long studentId);
    Optional<Resume> findByStoredFileName(String storedFileName);
}
