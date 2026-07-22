package com.example.OneStopBeautySchoolProject.schedulers;

import com.example.OneStopBeautySchoolProject.models.Enrollment;
import com.example.OneStopBeautySchoolProject.repositories.EnrollmentRepository;
import com.example.OneStopBeautySchoolProject.services.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class EnrollmentScheduler {

    private final EnrollmentRepository enrollmentRepository;
    private final EmailService emailService;

    /**
     * Runs daily at 1:00 AM to process expired course enrollments.
     */
    @Scheduled(cron = "0 0 1 * * ?")
    @Transactional
    public void processExpiredEnrollments() {
        System.out.println("Starting daily scan for expired course enrollments...");
        
        LocalDateTime now = LocalDateTime.now();
        List<Enrollment> expiredList = enrollmentRepository.findExpiredEnrollments(now);
        
        for (Enrollment enrollment : expiredList) {
            enrollment.setStatus("EXPIRED");
            enrollmentRepository.save(enrollment);
            
            System.out.println("Enrollment ID " + enrollment.getId() + " for student " + 
                               enrollment.getStudent().getUsername() + " in course " + 
                               enrollment.getCourse().getTitle() + " has expired.");
            
            // Send warning email notification
            if (enrollment.getStudent() != null && enrollment.getStudent().getEmail() != null) {
                String studentName = enrollment.getStudent().getFirstName() != null ? 
                                     enrollment.getStudent().getFirstName() : enrollment.getStudent().getUsername();
                emailService.sendExpiredEmail(
                        enrollment.getStudent().getEmail(),
                        studentName,
                        enrollment.getCourse().getTitle()
                );
            }
        }
        
        System.out.println("Completed daily scan for expired enrollments. Processed count: " + expiredList.size());
    }

    /**
     * Runs daily at 1:15 AM to send warning notifications for enrollments expiring in exactly 3 days.
     */
    @Scheduled(cron = "0 15 1 * * ?")
    @Transactional
    public void processExpirationWarnings() {
        System.out.println("Starting daily scan for course enrollments expiring in 3 days...");

        // Expiry date range: exactly 3 days from now
        LocalDateTime startRange = LocalDateTime.now().plusDays(3).with(LocalTime.MIN);
        LocalDateTime endRange = LocalDateTime.now().plusDays(3).with(LocalTime.MAX);

        List<Enrollment> warningList = enrollmentRepository.findEnrollmentsExpiringBetween(startRange, endRange);

        for (Enrollment enrollment : warningList) {
            System.out.println("Enrollment ID " + enrollment.getId() + " for student " + 
                               enrollment.getStudent().getUsername() + " is expiring in 3 days.");

            if (enrollment.getStudent() != null && enrollment.getStudent().getEmail() != null) {
                String studentName = enrollment.getStudent().getFirstName() != null ? 
                                     enrollment.getStudent().getFirstName() : enrollment.getStudent().getUsername();
                emailService.sendExpirationWarningEmail(
                        enrollment.getStudent().getEmail(),
                        studentName,
                        enrollment.getCourse().getTitle(),
                        3
                );
            }
        }

        System.out.println("Completed daily scan for upcoming expirations. Processed count: " + warningList.size());
    }
}
