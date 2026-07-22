package com.example.OneStopBeautySchoolProject.services;

import com.example.OneStopBeautySchoolProject.models.Account;
import com.example.OneStopBeautySchoolProject.models.Course;
import com.example.OneStopBeautySchoolProject.models.Enrollment;
import com.example.OneStopBeautySchoolProject.repositories.AccountRepository;
import com.example.OneStopBeautySchoolProject.repositories.CourseRepository;
import com.example.OneStopBeautySchoolProject.repositories.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final EmailService emailService;
    private final AccountRepository accountRepository;
    private final CourseRepository courseRepository;
    private final com.example.OneStopBeautySchoolProject.repositories.CoursePricingOptionRepository pricingOptionRepository;
    private final com.example.OneStopBeautySchoolProject.repositories.PaymentRecordRepository paymentRecordRepository;

    public List<Enrollment> getEnrollmentsByCourse(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId);
    }

    public List<Enrollment> getMyEnrollments(String username) {
        return enrollmentRepository.findByStudent_Username(username);
    }

    @Transactional
    public Enrollment enrollStudent(Enrollment enrollment) {
        // Ensure student and course are fully loaded if only IDs were provided
        if (enrollment.getStudent() != null && enrollment.getStudent().getId() != null) {
            Account student = accountRepository.findById(enrollment.getStudent().getId())
                .orElseThrow(() -> new RuntimeException("Student not found"));
            enrollment.setStudent(student);
        }
        if (enrollment.getCourse() != null && enrollment.getCourse().getId() != null) {
            Course course = courseRepository.findById(enrollment.getCourse().getId())
                .orElseThrow(() -> new RuntimeException("Course not found"));
            enrollment.setCourse(course);
        }

        // Manually enrolled students receive a default 6-month access period
        enrollment.setExpiryDate(java.time.LocalDateTime.now().plusMonths(6));

        Enrollment saved = enrollmentRepository.save(enrollment);
        
        // Send notification email
        if (saved.getStudent() != null && saved.getStudent().getEmail() != null) {
            String studentName = saved.getStudent().getFirstName() != null ? saved.getStudent().getFirstName() : saved.getStudent().getUsername();
            String courseName = saved.getCourse() != null ? saved.getCourse().getTitle() : "Your Course";
            emailService.sendEnrollmentConfirmation(saved.getStudent().getEmail(), studentName, courseName);
        }
        
        return saved;
    }

    @Transactional
    public void enrollByEmail(Long courseId, String email, Double pricePaid, String stripeSessionId) {
        enrollByEmail(courseId, email, pricePaid, stripeSessionId, null);
    }

    @Transactional
    public void enrollByEmail(Long courseId, String email, Double pricePaid, String stripeSessionId, Long pricingOptionId) {
        if (email == null) {
            throw new RuntimeException("Cannot enroll: email is null");
        }
        
        String cleanEmail = email.trim().toLowerCase();
        System.out.println("Attempting auto-enrollment for email: " + cleanEmail + " and courseId: " + courseId);

        // Find student by email
        Account student = accountRepository.findByEmail(cleanEmail)
                .orElseGet(() -> accountRepository.findByEmail(email.trim())
                .orElseThrow(() -> new RuntimeException("Student not found with email: " + email)));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));

        // Calculate expiry date and parse option details if pricing option is selected
        java.time.LocalDateTime expiryDate = null;
        String optionName = "Standard Course Access";
        Integer durationDays = null;
        if (pricingOptionId != null) {
            com.example.OneStopBeautySchoolProject.models.CoursePricingOption option = pricingOptionRepository.findById(pricingOptionId).orElse(null);
            if (option != null) {
                expiryDate = java.time.LocalDateTime.now().plusDays(option.getDurationDays());
                optionName = option.getName();
                durationDays = option.getDurationDays();
            }
        }

        // Check if already enrolled to avoid duplicates
        Enrollment existingEnrollment = enrollmentRepository.findByStudentId(student.getId())
                .stream()
                .filter(e -> e.getCourse().getId().equals(courseId))
                .findFirst()
                .orElse(null);

        if (existingEnrollment == null) {
            Enrollment enrollment = new Enrollment();
            enrollment.setStudent(student);
            enrollment.setCourse(course);
            enrollment.setStatus("ACTIVE");
            enrollment.setPricePaid(pricePaid);
            enrollment.setStripeSessionId(stripeSessionId);
            enrollment.setExpiryDate(expiryDate);
            enrollmentRepository.save(enrollment);

            System.out.println("Enrollment record created for " + student.getUsername() + " with expiry: " + expiryDate);

            // Log permanent payment record
            com.example.OneStopBeautySchoolProject.models.PaymentRecord paymentRecord = new com.example.OneStopBeautySchoolProject.models.PaymentRecord();
            paymentRecord.setStudent(student);
            paymentRecord.setCourse(course);
            paymentRecord.setPricingOptionName(optionName);
            paymentRecord.setPricePaid(pricePaid);
            paymentRecord.setDurationDays(durationDays);
            paymentRecord.setExpiryDate(expiryDate);
            paymentRecord.setStripeSessionId(stripeSessionId);
            paymentRecordRepository.save(paymentRecord);

            // Send notification email
            String studentName = student.getFirstName() != null ? student.getFirstName() : student.getUsername();
            emailService.sendEnrollmentConfirmation(student.getEmail(), studentName, course.getTitle());
        } else {
            // If they were previously dropped or refunded or expired, reactivate their enrollment
            if ("DROPPED".equals(existingEnrollment.getStatus()) || "REFUNDED".equals(existingEnrollment.getStatus()) || "EXPIRED".equals(existingEnrollment.getStatus())) {
                existingEnrollment.setStatus("ACTIVE");
                existingEnrollment.setPricePaid(pricePaid);
                existingEnrollment.setStripeSessionId(stripeSessionId);
                existingEnrollment.setUnenrollmentDate(null);
                existingEnrollment.setUnenrollmentReason(null);
                existingEnrollment.setExpiryDate(expiryDate);
                existingEnrollment.setEnrollmentDate(java.time.LocalDateTime.now());
                enrollmentRepository.save(existingEnrollment);

                System.out.println("Re-activated enrollment for " + student.getUsername() + " with expiry: " + expiryDate);

                // Log permanent payment record (even for renewals/re-activations, we need a new transaction)
                com.example.OneStopBeautySchoolProject.models.PaymentRecord paymentRecord = new com.example.OneStopBeautySchoolProject.models.PaymentRecord();
                paymentRecord.setStudent(student);
                paymentRecord.setCourse(course);
                paymentRecord.setPricingOptionName(optionName);
                paymentRecord.setPricePaid(pricePaid);
                paymentRecord.setDurationDays(durationDays);
                paymentRecord.setExpiryDate(expiryDate);
                paymentRecord.setStripeSessionId(stripeSessionId);
                paymentRecordRepository.save(paymentRecord);

                String studentName = student.getFirstName() != null ? student.getFirstName() : student.getUsername();
                emailService.sendEnrollmentConfirmation(student.getEmail(), studentName, course.getTitle());
            } else {
                java.time.LocalDateTime newExpiryDate = null;
                if (pricingOptionId != null) {
                    com.example.OneStopBeautySchoolProject.models.CoursePricingOption option = pricingOptionRepository.findById(pricingOptionId).orElse(null);
                    if (option != null) {
                        if (existingEnrollment.getExpiryDate() != null && existingEnrollment.getExpiryDate().isAfter(java.time.LocalDateTime.now())) {
                            newExpiryDate = existingEnrollment.getExpiryDate().plusDays(option.getDurationDays());
                        } else {
                            newExpiryDate = java.time.LocalDateTime.now().plusDays(option.getDurationDays());
                        }
                    }
                }

                existingEnrollment.setPricePaid(pricePaid);
                existingEnrollment.setStripeSessionId(stripeSessionId);
                existingEnrollment.setExpiryDate(newExpiryDate);
                enrollmentRepository.save(existingEnrollment);

                System.out.println("Extended active enrollment for " + student.getUsername() + " to new expiry: " + newExpiryDate);

                // Log permanent payment record for early renewal
                com.example.OneStopBeautySchoolProject.models.PaymentRecord paymentRecord = new com.example.OneStopBeautySchoolProject.models.PaymentRecord();
                paymentRecord.setStudent(student);
                paymentRecord.setCourse(course);
                paymentRecord.setPricingOptionName(optionName);
                paymentRecord.setPricePaid(pricePaid);
                paymentRecord.setDurationDays(durationDays);
                paymentRecord.setExpiryDate(newExpiryDate);
                paymentRecord.setStripeSessionId(stripeSessionId);
                paymentRecordRepository.save(paymentRecord);

                String studentName = student.getFirstName() != null ? student.getFirstName() : student.getUsername();
                emailService.sendEnrollmentConfirmation(student.getEmail(), studentName, course.getTitle());
            }
        }
    }

    @Transactional
    public void unenrollStudent(Long id) {
        // Fallback for hard delete if strictly necessary, 
        // but prefer updateStatus("DROPPED") for auditing.
        enrollmentRepository.deleteById(id);
    }

    @Transactional
    public Enrollment updateStatus(Long id, String status, String unenrollmentReason) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));
        
        enrollment.setStatus(status);
        
        if ("DROPPED".equalsIgnoreCase(status) || "REFUNDED".equalsIgnoreCase(status)) {
            enrollment.setUnenrollmentDate(java.time.LocalDateTime.now());
            enrollment.setUnenrollmentReason(unenrollmentReason);
        }
        
        return enrollmentRepository.save(enrollment);
    }
}
