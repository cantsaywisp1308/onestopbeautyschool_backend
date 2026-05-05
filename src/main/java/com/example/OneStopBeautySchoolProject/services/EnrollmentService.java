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
    public void unenrollStudent(Long id) {
        enrollmentRepository.deleteById(id);
    }

    @Transactional
    public Enrollment updateStatus(Long id, String status) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));
        enrollment.setStatus(status);
        return enrollmentRepository.save(enrollment);
    }
}
