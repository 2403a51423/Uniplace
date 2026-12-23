package com.example.campusplacement.repository;

import com.example.campusplacement.entity.ApprovalStatus;
import com.example.campusplacement.entity.PlacementStatus;
import com.example.campusplacement.entity.Student;
import com.example.campusplacement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUser(User user);
    Optional<Student> findByUserId(Long userId);
    Optional<Student> findByRollNumberIgnoreCase(String rollNumber);
    boolean existsByRollNumberIgnoreCase(String rollNumber);
    List<Student> findAllByOrderByCreatedAtDesc();
    List<Student> findByDepartmentId(Long departmentId);
    List<Student> findByVerified(boolean verified);
    List<Student> findByApprovalStatusOrderByCreatedAtDesc(ApprovalStatus status);
    long countByPlacementStatus(PlacementStatus status);
    long countByVerified(boolean verified);
    long countByApprovalStatus(ApprovalStatus status);
    long countByDepartmentId(Long departmentId);
    long countByDepartmentIdAndPlacementStatus(Long departmentId, PlacementStatus status);

    @Query("SELECT DISTINCT s.academicYear FROM Student s ORDER BY s.academicYear DESC")
    List<String> findDistinctAcademicYears();

    @Query("SELECT s FROM Student s WHERE " +
           "(:deptId IS NULL OR s.department.id = :deptId) AND " +
           "(:year IS NULL OR :year = '' OR s.academicYear = :year) AND " +
           "(:status IS NULL OR s.placementStatus = :status) AND " +
           "(:approvalStatus IS NULL OR s.approvalStatus = :approvalStatus) " +
           "ORDER BY s.user.fullName ASC")
    List<Student> filterStudents(@Param("deptId") Long deptId,
                                 @Param("year") String year,
                                 @Param("status") PlacementStatus status,
                                 @Param("approvalStatus") ApprovalStatus approvalStatus);

    default List<Student> filterStudents(Long deptId, String year, PlacementStatus status) {
        return filterStudents(deptId, year, status, null);
    }
}
