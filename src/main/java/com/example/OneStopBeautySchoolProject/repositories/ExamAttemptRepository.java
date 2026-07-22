package com.example.OneStopBeautySchoolProject.repositories;

import com.example.OneStopBeautySchoolProject.models.Account;
import com.example.OneStopBeautySchoolProject.models.ExamAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {
    List<ExamAttempt> findByStudentOrderBySubmitTimeDesc(Account student);
    
    List<ExamAttempt> findByStudentAndSubmitTimeNotNullOrderBySubmitTimeDesc(Account student);
    
    ExamAttempt findFirstByStudentAndExamAndSubmitTimeIsNull(Account student, com.example.OneStopBeautySchoolProject.models.Exam exam);
    
    List<ExamAttempt> findByStudentAndSubmitTimeIsNull(Account student);

    @org.springframework.data.jpa.repository.Query("SELECT AVG(ea.score) FROM ExamAttempt ea WHERE ea.score IS NOT NULL")
    Double getGlobalAverageScore();
}
