package com.example.OneStopBeautySchoolProject.services;

import com.example.OneStopBeautySchoolProject.models.Course;
import com.example.OneStopBeautySchoolProject.models.Exam;
import com.example.OneStopBeautySchoolProject.repositories.CourseRepository;
import com.example.OneStopBeautySchoolProject.repositories.ExamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final ExamRepository examRepository;

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public List<Course> getPublishedCourses() {
        return courseRepository.findByPublishedTrue();
    }


    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));
    }

    @Transactional
    public void addExamToCourse(Long courseId, Long examId) {
        Course course = getCourseById(courseId);
        com.example.OneStopBeautySchoolProject.models.Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found with id: " + examId));
        
        if (!course.getExams().contains(exam)) {
            course.getExams().add(exam);
            courseRepository.save(course);
        }
    }

    @Transactional
    public void removeExamFromCourse(Long courseId, Long examId) {
        Course course = getCourseById(courseId);
        course.getExams().removeIf(e -> e.getId().equals(examId));
        courseRepository.save(course);
    }

    @Transactional
    public Course createCourse(Course course) {
        return courseRepository.save(course);
    }

    @Transactional
    public Course updateCourse(Long id, Course updatedData) {
        Course existing = getCourseById(id);
        existing.setTitle(updatedData.getTitle());
        existing.setDescription(updatedData.getDescription());
        existing.setThumbnailUrl(updatedData.getThumbnailUrl());
        existing.setPrice(updatedData.getPrice());
        existing.setPublished(updatedData.isPublished());
        return courseRepository.save(existing);
    }

    @Transactional
    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }
}
