package com.example.OneStopBeautySchoolProject.repositories;

import com.example.OneStopBeautySchoolProject.models.CoursePricingOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoursePricingOptionRepository extends JpaRepository<CoursePricingOption, Long> {
    List<CoursePricingOption> findByCourseId(Long courseId);
}
