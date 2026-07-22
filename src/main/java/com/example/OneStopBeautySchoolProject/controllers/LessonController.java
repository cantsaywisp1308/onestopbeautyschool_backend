package com.example.OneStopBeautySchoolProject.controllers;

import com.example.OneStopBeautySchoolProject.models.Lesson;
import com.example.OneStopBeautySchoolProject.services.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;

    @GetMapping
    public ResponseEntity<List<Lesson>> getAllLessons() {
        return ResponseEntity.ok(lessonService.getAllLessons());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Lesson> getLessonById(@PathVariable Long id) {
        return ResponseEntity.ok(lessonService.getLessonById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Lesson> createLesson(@RequestBody Lesson lesson) {
        return ResponseEntity.ok(lessonService.createLesson(lesson));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Lesson> updateLesson(@PathVariable Long id, @RequestBody Lesson lesson) {
        return ResponseEntity.ok(lessonService.updateLesson(id, lesson));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{lessonId}/topics/{topicId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Lesson> addTopicToLesson(@PathVariable Long lessonId, @PathVariable Long topicId) {
        return ResponseEntity.ok(lessonService.addTopicToLesson(lessonId, topicId));
    }

    @DeleteMapping("/{lessonId}/topics/{topicId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Lesson> removeTopicFromLesson(@PathVariable Long lessonId, @PathVariable Long topicId) {
        return ResponseEntity.ok(lessonService.removeTopicFromLesson(lessonId, topicId));
    }

    @GetMapping("/{lessonId}/topics")
    public ResponseEntity<List<com.example.OneStopBeautySchoolProject.models.Topic>> getTopicsForLesson(@PathVariable Long lessonId) {
        return ResponseEntity.ok(lessonService.getTopicsForLesson(lessonId));
    }
}
