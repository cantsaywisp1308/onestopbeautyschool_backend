package com.example.OneStopBeautySchoolProject.repositories;

import com.example.OneStopBeautySchoolProject.models.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByCourseId(Long courseId);
    List<Enrollment> findByStudentId(Long studentId);
    List<Enrollment> findByStudent_Username(String username);

    @org.springframework.data.jpa.repository.Query("SELECT SUM(e.pricePaid) FROM Enrollment e WHERE e.pricePaid IS NOT NULL")
    Double sumAllTimeRevenue();

    @org.springframework.data.jpa.repository.Query("SELECT SUM(e.pricePaid) FROM Enrollment e WHERE e.pricePaid IS NOT NULL AND e.enrollmentDate >= :startOfMonth")
    Double sumRevenueThisMonth(@org.springframework.data.repository.query.Param("startOfMonth") java.time.LocalDateTime startOfMonth);

    @org.springframework.data.jpa.repository.Query("SELECT COUNT(e) FROM Enrollment e WHERE e.enrollmentDate >= :startOfMonth")
    Long countEnrollmentsThisMonth(@org.springframework.data.repository.query.Param("startOfMonth") java.time.LocalDateTime startOfMonth);

    @org.springframework.data.jpa.repository.Query("SELECT e FROM Enrollment e WHERE e.status = 'ACTIVE' AND e.expiryDate IS NOT NULL AND e.expiryDate < :now")
    List<Enrollment> findExpiredEnrollments(@org.springframework.data.repository.query.Param("now") java.time.LocalDateTime now);

    @org.springframework.data.jpa.repository.Query("SELECT e FROM Enrollment e WHERE e.status = 'ACTIVE' AND e.expiryDate IS NOT NULL AND e.expiryDate >= :startRange AND e.expiryDate < :endRange")
    List<Enrollment> findEnrollmentsExpiringBetween(
        @org.springframework.data.repository.query.Param("startRange") java.time.LocalDateTime startRange,
        @org.springframework.data.repository.query.Param("endRange") java.time.LocalDateTime endRange
    );
}
