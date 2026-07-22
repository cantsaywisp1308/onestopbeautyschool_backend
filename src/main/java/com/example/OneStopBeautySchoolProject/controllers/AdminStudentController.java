package com.example.OneStopBeautySchoolProject.controllers;

import com.example.OneStopBeautySchoolProject.models.Account;
import com.example.OneStopBeautySchoolProject.models.Enrollment;
import com.example.OneStopBeautySchoolProject.models.ExamAttempt;
import com.example.OneStopBeautySchoolProject.repositories.AccountRepository;
import com.example.OneStopBeautySchoolProject.repositories.EnrollmentRepository;
import com.example.OneStopBeautySchoolProject.repositories.ExamAttemptRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/students")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminStudentController {

    private final AccountRepository accountRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ExamAttemptRepository examAttemptRepository;

    @Data
    public static class StudentDetailsDTO {
        private Account profile;
        private List<Enrollment> enrollments;
        private List<ExamAttempt> attempts;
    }

    @GetMapping
    public ResponseEntity<List<Account>> getAllStudents() {
        List<Account> students = accountRepository.findAll().stream()
                .filter(a -> a.getRole() != null && 
                            ("student".equalsIgnoreCase(a.getRole().trim()) || 
                             "ROLE_STUDENT".equalsIgnoreCase(a.getRole().trim()) ||
                             "USER".equalsIgnoreCase(a.getRole().trim())))
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(students);
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<StudentDetailsDTO> getStudentDetails(@PathVariable Long id) {
        Account account = accountRepository.findById(id).orElse(null);
        if (account == null) {
            return ResponseEntity.notFound().build();
        }

        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(id);
        List<ExamAttempt> attempts = examAttemptRepository.findByStudentOrderBySubmitTimeDesc(account);

        StudentDetailsDTO dto = new StudentDetailsDTO();
        dto.setProfile(account);
        dto.setEnrollments(enrollments);
        dto.setAttempts(attempts);

        return ResponseEntity.ok(dto);
    }
}
