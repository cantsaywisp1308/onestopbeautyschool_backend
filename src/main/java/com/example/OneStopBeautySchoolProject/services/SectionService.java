package com.example.OneStopBeautySchoolProject.services;

import com.example.OneStopBeautySchoolProject.models.Lesson;
import com.example.OneStopBeautySchoolProject.models.Section;
import com.example.OneStopBeautySchoolProject.repositories.LessonRepository;
import com.example.OneStopBeautySchoolProject.repositories.SectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SectionService {

    private final SectionRepository sectionRepository;
    private final LessonRepository lessonRepository;

    public List<Section> getSectionsByLesson(Long lessonId) {
        return sectionRepository.findByLessonIdOrderByOrderIndexAsc(lessonId);
    }

    @Transactional
    public Section createSection(Long lessonId, Section section) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));
        section.setLesson(lesson);
        return sectionRepository.save(section);
    }

    @Transactional
    public Section updateSection(Long id, Section updatedData) {
        Section existing = sectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Section not found"));
        existing.setTitle(updatedData.getTitle());
        existing.setTextContent(updatedData.getTextContent());
        existing.setImageUrl(updatedData.getImageUrl());
        existing.setVideoUrl(updatedData.getVideoUrl());
        existing.setOrderIndex(updatedData.getOrderIndex());
        return sectionRepository.save(existing);
    }

    @Transactional
    public void deleteSection(Long id) {
        sectionRepository.deleteById(id);
    }
}
