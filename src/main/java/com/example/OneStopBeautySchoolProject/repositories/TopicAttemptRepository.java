package com.example.OneStopBeautySchoolProject.repositories;

import com.example.OneStopBeautySchoolProject.models.Account;
import com.example.OneStopBeautySchoolProject.models.TopicAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopicAttemptRepository extends JpaRepository<TopicAttempt, Long> {
    List<TopicAttempt> findByStudentOrderBySubmitTimeDesc(Account student);
}
