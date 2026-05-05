package com.example.OneStopBeautySchoolProject.controllers;

import com.example.OneStopBeautySchoolProject.models.*;
import com.example.OneStopBeautySchoolProject.repositories.AccountRepository;
import com.example.OneStopBeautySchoolProject.repositories.ExamRepository;
import com.example.OneStopBeautySchoolProject.repositories.TopicRepository;
import com.example.OneStopBeautySchoolProject.services.ExamAttemptService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attempts")
@RequiredArgsConstructor
public class AttemptController {

    private final ExamAttemptService examAttemptService;
    private final AccountRepository accountRepository;
    private final TopicRepository topicRepository;
    private final ExamRepository examRepository;

    @Data
    public static class SubmissionDTO {
        private Long topicId;
        private Long examId;
        private Map<Long, Long> answers; // questionId -> optionId
    }

    @Data
    @lombok.Builder
    public static class AttemptResponseDTO {
        private Long id;
        private int score;
        private int totalQuestions;
        private String activityName;
        private java.time.LocalDateTime submitTime;
    }

    @Data
    @lombok.Builder
    public static class StartExamResponseDTO {
        private Long attemptId;
        private Long timeLeftSeconds;
    }

    @PostMapping("/exams/{examId}/start")
    public ResponseEntity<StartExamResponseDTO> startExam(Authentication authentication, @PathVariable Long examId) {
        Account student = accountRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        ExamAttempt attempt = examAttemptService.startOrResumeExamAttempt(examId, student);
        
        // Calculate time left
        Long timeLeftSeconds = null;
        if (attempt.getExam().getDurationMinutes() != null && attempt.getExam().getDurationMinutes() > 0) {
            long durationSeconds = attempt.getExam().getDurationMinutes() * 60L;
            long elapsedSeconds = java.time.Duration.between(attempt.getStartTime(), java.time.LocalDateTime.now()).getSeconds();
            timeLeftSeconds = durationSeconds - elapsedSeconds;
            if (timeLeftSeconds < 0) timeLeftSeconds = 0L;
        }

        StartExamResponseDTO response = StartExamResponseDTO.builder()
                .attemptId(attempt.getId())
                .timeLeftSeconds(timeLeftSeconds)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/submit")
    public ResponseEntity<AttemptResponseDTO> submitAttempt(Authentication authentication, @RequestBody SubmissionDTO submission) {
        Account student = accountRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String activityName;
        Long id;
        int score;
        LocalDateTime submitTime;
        int totalQuestions = submission.getAnswers() != null ? submission.getAnswers().size() : 0;

        if (submission.getTopicId() != null) {
            Topic topic = topicRepository.findById(submission.getTopicId())
                .orElseThrow(() -> new RuntimeException("Topic not found"));
            
            activityName = topic.getName();
            TopicAttempt attempt = examAttemptService.submitTopicAttempt(submission.getTopicId(), submission.getAnswers(), student);
            id = attempt.getId();
            score = attempt.getScore();
            submitTime = attempt.getSubmitTime();

        } else if (submission.getExamId() != null) {
            Exam exam = examRepository.findById(submission.getExamId())
                .orElseThrow(() -> new RuntimeException("Exam not found"));
            
            activityName = exam.getName();
            ExamAttempt attempt = examAttemptService.submitExamAttempt(submission.getExamId(), submission.getAnswers(), student);
            id = attempt.getId();
            score = attempt.getScore();
            submitTime = attempt.getSubmitTime();
        } else {
            return ResponseEntity.badRequest().build();
        }

        AttemptResponseDTO response = AttemptResponseDTO.builder()
                .id(id)
                .score(score)
                .totalQuestions(totalQuestions)
                .activityName(activityName)
                .submitTime(submitTime)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/exams/active")
    public ResponseEntity<List<Long>> getActiveExams(Authentication authentication) {
        Account student = accountRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<ExamAttempt> active = examAttemptService.getActiveExamAttempts(student);
        
        List<Long> activeExamIds = active.stream()
                .map(a -> a.getExam().getId())
                .collect(java.util.stream.Collectors.toList());

        return ResponseEntity.ok(activeExamIds);
    }

    @GetMapping("/me")
    public ResponseEntity<List<Object>> getMyHistory(Authentication authentication) {
        Account student = accountRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(examAttemptService.getAllStudentHistory(student));
    }

}
