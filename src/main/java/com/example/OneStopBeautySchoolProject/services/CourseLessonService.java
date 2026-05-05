package com.example.OneStopBeautySchoolProject.services;

import com.example.OneStopBeautySchoolProject.models.Course;
import com.example.OneStopBeautySchoolProject.models.CourseLesson;
import com.example.OneStopBeautySchoolProject.models.Lesson;
import com.example.OneStopBeautySchoolProject.repositories.CourseLessonRepository;
import com.example.OneStopBeautySchoolProject.repositories.CourseRepository;
import com.example.OneStopBeautySchoolProject.repositories.LessonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseLessonService {

    private final CourseLessonRepository courseLessonRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;

    public List<CourseLesson> getLessonsByCourse(Long courseId) {
        return courseLessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
    }

    @Transactional
    public CourseLesson addLessonToCourse(Long courseId, Long lessonId, int orderIndex) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        CourseLesson courseLesson = new CourseLesson();
        courseLesson.setCourse(course);
        courseLesson.setLesson(lesson);
        courseLesson.setOrderIndex(orderIndex);

        return courseLessonRepository.save(courseLesson);
    }

    @Transactional
    public void removeLessonFromCourse(Long courseLessonId) {
        courseLessonRepository.deleteById(courseLessonId);
    }

    @Transactional
    public CourseLesson updateLessonOrder(Long courseLessonId, int newOrderIndex) {
        CourseLesson cl = courseLessonRepository.findById(courseLessonId)
                .orElseThrow(() -> new RuntimeException("CourseLesson not found"));
        cl.setOrderIndex(newOrderIndex);
        return courseLessonRepository.save(cl);
    }
}
