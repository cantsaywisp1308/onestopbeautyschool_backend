package com.example.OneStopBeautySchoolProject.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardMetricsDTO {
    private Double totalRevenueAllTime;
    private Double totalRevenueThisMonth;
    private Long totalStudents;
    private Long newEnrollmentsThisMonth;
    private Long totalCourses;
    private Long totalQuestions;
    private Double averageExamScore;
}
