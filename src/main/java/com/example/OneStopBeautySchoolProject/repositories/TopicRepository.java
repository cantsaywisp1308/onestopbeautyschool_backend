package com.example.OneStopBeautySchoolProject.repositories;

import com.example.OneStopBeautySchoolProject.models.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {
}
