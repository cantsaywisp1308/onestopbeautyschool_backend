package com.example.OneStopBeautySchoolProject.controllers;

import com.example.OneStopBeautySchoolProject.models.Course;
import com.example.OneStopBeautySchoolProject.models.CourseLesson;
import com.example.OneStopBeautySchoolProject.services.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class CourseController {

    private final CourseService courseService;
    private final com.example.OneStopBeautySchoolProject.repositories.CoursePricingOptionRepository pricingOptionRepository;
    private final com.example.OneStopBeautySchoolProject.repositories.CourseRepository courseRepository;

    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(courseService.getPublishedCourses());
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Course>> getAllCoursesForAdmin() {
        return ResponseEntity.ok(courseService.getAllCourses());
    }


    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Course> createCourse(@RequestBody Course course) {
        return ResponseEntity.ok(courseService.createCourse(course));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Course> updateCourse(@PathVariable Long id, @RequestBody Course course) {
        return ResponseEntity.ok(courseService.updateCourse(id, course));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{courseId}/exams/{examId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> addExamToCourse(@PathVariable Long courseId, @PathVariable Long examId) {
        courseService.addExamToCourse(courseId, examId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{courseId}/exams/{examId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> removeExamFromCourse(@PathVariable Long courseId, @PathVariable Long examId) {
        courseService.removeExamFromCourse(courseId, examId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{courseId}/pricing-options")
    public ResponseEntity<List<com.example.OneStopBeautySchoolProject.models.CoursePricingOption>> getPricingOptions(@PathVariable Long courseId) {
        return ResponseEntity.ok(pricingOptionRepository.findByCourseId(courseId));
    }

    @PostMapping("/{courseId}/pricing-options")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<com.example.OneStopBeautySchoolProject.models.CoursePricingOption> createPricingOption(
            @PathVariable Long courseId,
            @RequestBody com.example.OneStopBeautySchoolProject.models.CoursePricingOption option) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        option.setCourse(course);
        return ResponseEntity.ok(pricingOptionRepository.save(option));
    }

    @PutMapping("/pricing-options/{optionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<com.example.OneStopBeautySchoolProject.models.CoursePricingOption> updatePricingOption(
            @PathVariable Long optionId,
            @RequestBody com.example.OneStopBeautySchoolProject.models.CoursePricingOption optionDetails) {
        com.example.OneStopBeautySchoolProject.models.CoursePricingOption option = pricingOptionRepository.findById(optionId)
                .orElseThrow(() -> new RuntimeException("Pricing option not found"));
        option.setName(optionDetails.getName());
        option.setPrice(optionDetails.getPrice());
        option.setDurationDays(optionDetails.getDurationDays());
        return ResponseEntity.ok(pricingOptionRepository.save(option));
    }

    @DeleteMapping("/pricing-options/{optionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePricingOption(@PathVariable Long optionId) {
        pricingOptionRepository.deleteById(optionId);
        return ResponseEntity.noContent().build();
    }
}
