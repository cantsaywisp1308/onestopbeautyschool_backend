package com.example.OneStopBeautySchoolProject.controllers;

import com.example.OneStopBeautySchoolProject.models.CourseLesson;
import com.example.OneStopBeautySchoolProject.services.CourseLessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses/{courseId}/lessons")
@RequiredArgsConstructor
public class CourseLessonController {

    private final CourseLessonService courseLessonService;

    @GetMapping
    public ResponseEntity<List<CourseLesson>> getLessonsByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(courseLessonService.getLessonsByCourse(courseId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseLesson> addLessonToCourse(@PathVariable Long courseId, @RequestBody Map<String, Integer> body) {
        Long lessonId = Long.valueOf(body.get("lessonId"));
        int orderIndex = body.getOrDefault("orderIndex", 0);
        return ResponseEntity.ok(courseLessonService.addLessonToCourse(courseId, lessonId, orderIndex));
    }

    @PatchMapping("/{courseLessonId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseLesson> updateLessonOrder(@PathVariable Long courseId, @PathVariable Long courseLessonId, @RequestBody Map<String, Integer> body) {
        int orderIndex = body.get("orderIndex");
        return ResponseEntity.ok(courseLessonService.updateLessonOrder(courseLessonId, orderIndex));
    }

    @DeleteMapping("/{courseLessonId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> removeLessonFromCourse(@PathVariable Long courseId, @PathVariable Long courseLessonId) {
        courseLessonService.removeLessonFromCourse(courseLessonId);
        return ResponseEntity.noContent().build();
    }
}
