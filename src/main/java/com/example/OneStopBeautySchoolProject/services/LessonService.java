package com.example.OneStopBeautySchoolProject.services;

import com.example.OneStopBeautySchoolProject.models.Lesson;
import com.example.OneStopBeautySchoolProject.repositories.LessonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LessonService {

    private final LessonRepository lessonRepository;
    private final com.example.OneStopBeautySchoolProject.repositories.TopicRepository topicRepository;

    public List<Lesson> getAllLessons() {
        return lessonRepository.findAll();
    }

    public Lesson getLessonById(Long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lesson not found with id: " + id));
    }

    @Transactional
    public Lesson createLesson(Lesson lesson) {
        return lessonRepository.save(lesson);
    }

    @Transactional
    public Lesson updateLesson(Long id, Lesson updatedData) {
        Lesson existing = getLessonById(id);
        existing.setTitle(updatedData.getTitle());
        return lessonRepository.save(existing);
    }

    @Transactional
    public void deleteLesson(Long id) {
        lessonRepository.deleteById(id);
    }

    @Transactional
    public Lesson addTopicToLesson(Long lessonId, Long topicId) {
        Lesson lesson = getLessonById(lessonId);
        com.example.OneStopBeautySchoolProject.models.Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new RuntimeException("Topic not found with id: " + topicId));
        
        if (!lesson.getTopics().contains(topic)) {
            lesson.getTopics().add(topic);
        }
        return lessonRepository.save(lesson);
    }

    @Transactional
    public Lesson removeTopicFromLesson(Long lessonId, Long topicId) {
        Lesson lesson = getLessonById(lessonId);
        lesson.getTopics().removeIf(t -> t.getId().equals(topicId));
        return lessonRepository.save(lesson);
    }

    public List<com.example.OneStopBeautySchoolProject.models.Topic> getTopicsForLesson(Long lessonId) {
        Lesson lesson = getLessonById(lessonId);
        // Force initialization if lazy loaded, though it should be eagerly available within the session
        return new java.util.ArrayList<>(lesson.getTopics());
    }
}
