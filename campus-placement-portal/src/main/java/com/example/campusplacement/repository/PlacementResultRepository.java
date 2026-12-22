package com.example.campusplacement.repository;

import com.example.campusplacement.entity.PlacementResult;
import com.example.campusplacement.entity.ResultStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlacementResultRepository extends JpaRepository<PlacementResult, Long> {
    Optional<PlacementResult> findByApplicationId(Long applicationId);
    List<PlacementResult> findByStudentIdOrderByDeclaredAtDesc(Long studentId);
    List<PlacementResult> findByCompanyIdOrderByDeclaredAtDesc(Long companyId);
    List<PlacementResult> findByDriveIdOrderByDeclaredAtDesc(Long driveId);
    List<PlacementResult> findAllByOrderByDeclaredAtDesc();
    long countByResultStatusIn(List<ResultStatus> statuses);

    @Query("SELECT r FROM PlacementResult r WHERE " +
           "(:year IS NULL OR :year = '' OR r.drive.academicYear = :year) AND " +
           "(:deptId IS NULL OR r.student.department.id = :deptId) AND " +
           "(:companyId IS NULL OR r.company.id = :companyId) AND " +
           "(:status IS NULL OR r.resultStatus = :status) " +
           "ORDER BY r.declaredAt DESC")
    List<PlacementResult> filterResults(@Param("year") String year,
                                        @Param("deptId") Long deptId,
                                        @Param("companyId") Long companyId,
                                        @Param("status") ResultStatus status);
}
