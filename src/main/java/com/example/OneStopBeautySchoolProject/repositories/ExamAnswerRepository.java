package com.example.OneStopBeautySchoolProject.repositories;

import com.example.OneStopBeautySchoolProject.models.ExamAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExamAnswerRepository extends JpaRepository<ExamAnswer, Long> {
}

