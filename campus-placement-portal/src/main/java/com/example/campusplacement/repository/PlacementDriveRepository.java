package com.example.campusplacement.repository;

import com.example.campusplacement.entity.DriveStatus;
import com.example.campusplacement.entity.PlacementDrive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PlacementDriveRepository extends JpaRepository<PlacementDrive, Long> {
    List<PlacementDrive> findAllByOrderByCreatedAtDesc();
    List<PlacementDrive> findByStatusOrderByDriveDateAsc(DriveStatus status);
    List<PlacementDrive> findByCompanyIdOrderByDriveDateDesc(Long companyId);
    List<PlacementDrive> findTop6ByStatusOrderByDriveDateAsc(DriveStatus status);
    long countByStatus(DriveStatus status);

    @Query("SELECT DISTINCT d.academicYear FROM PlacementDrive d ORDER BY d.academicYear DESC")
    List<String> findDistinctAcademicYears();

    @Query("SELECT d FROM PlacementDrive d WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR LOWER(d.company.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "   OR LOWER(d.jobRole) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "   OR LOWER(d.title) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:minPackage IS NULL OR d.salaryPackage >= :minPackage) AND " +
           "(:status IS NULL OR d.status = :status) AND " +
           "(:companyId IS NULL OR d.company.id = :companyId) " +
           "ORDER BY d.driveDate ASC, d.createdAt DESC")
    List<PlacementDrive> searchDrives(@Param("keyword") String keyword,
                                      @Param("minPackage") BigDecimal minPackage,
                                      @Param("status") DriveStatus status,
                                      @Param("companyId") Long companyId);
}
