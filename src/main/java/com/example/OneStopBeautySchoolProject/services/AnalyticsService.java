package com.example.OneStopBeautySchoolProject.services;

import com.example.OneStopBeautySchoolProject.dtos.DashboardMetricsDTO;
import com.example.OneStopBeautySchoolProject.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final EnrollmentRepository enrollmentRepository;
    private final AccountRepository accountRepository;
    private final CourseRepository courseRepository;
    private final QuestionRepository questionRepository;
    private final ExamAttemptRepository examAttemptRepository;

    public DashboardMetricsDTO getDashboardMetrics() {
        DashboardMetricsDTO metrics = new DashboardMetricsDTO();
        
        // Revenue
        Double allTimeRevenue = enrollmentRepository.sumAllTimeRevenue();
        metrics.setTotalRevenueAllTime(allTimeRevenue != null ? allTimeRevenue : 0.0);
        
        LocalDateTime startOfMonth = YearMonth.now().atDay(1).atStartOfDay();
        Double thisMonthRevenue = enrollmentRepository.sumRevenueThisMonth(startOfMonth);
        metrics.setTotalRevenueThisMonth(thisMonthRevenue != null ? thisMonthRevenue : 0.0);
        
        // Students & Enrollments
        metrics.setTotalStudents(accountRepository.countStudents());
        metrics.setNewEnrollmentsThisMonth(enrollmentRepository.countEnrollmentsThisMonth(startOfMonth));
        
        // Content
        metrics.setTotalCourses(courseRepository.count());
        metrics.setTotalQuestions(questionRepository.count());
        
        // Academic
        Double avgScore = examAttemptRepository.getGlobalAverageScore();
        metrics.setAverageExamScore(avgScore != null ? avgScore : 0.0);

        return metrics;
    }
}
