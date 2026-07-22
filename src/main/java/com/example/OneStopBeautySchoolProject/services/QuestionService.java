package com.example.OneStopBeautySchoolProject.services;

import com.example.OneStopBeautySchoolProject.models.Question;
import com.example.OneStopBeautySchoolProject.models.QuestionOption;
import com.example.OneStopBeautySchoolProject.repositories.QuestionOptionRepository;
import com.example.OneStopBeautySchoolProject.repositories.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final com.example.OneStopBeautySchoolProject.repositories.TopicRepository topicRepository;

    // Anyone can fetch questions
    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    public List<Question> getQuestionsByTopic(Long topicId) {
        return questionRepository.findByTopicId(topicId);
    }

    public Question getQuestionById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + id));
    }

    // Only 'admin' role can add, edit, or delete questions
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Question createQuestion(Question question) {
        if (question.getTopic() != null && question.getTopic().getId() != null) {
            com.example.OneStopBeautySchoolProject.models.Topic t = topicRepository.findById(question.getTopic().getId()).orElse(null);
            question.setTopic(t);
        }

        // Ensure bidirectional relationship is set before saving
        if (question.getOptions() != null) {
            for (QuestionOption option : question.getOptions()) {
                option.setQuestion(question);
            }
        }
        return questionRepository.save(question);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Question updateQuestion(Long id, Question updatedData) {
        Question existing = getQuestionById(id);

        existing.setQuestionText(updatedData.getQuestionText());
        existing.setGeneralExplanation(updatedData.getGeneralExplanation());
        
        if (updatedData.getTopic() != null && updatedData.getTopic().getId() != null) {
            com.example.OneStopBeautySchoolProject.models.Topic t = topicRepository.findById(updatedData.getTopic().getId()).orElse(null);
            existing.setTopic(t);
        } else {
            existing.setTopic(null);
        }

        existing.getOptions().clear();
        if (updatedData.getOptions() != null) {
            for (QuestionOption option : updatedData.getOptions()) {
                option.setQuestion(existing);
                existing.getOptions().add(option);
            }
        }

        return questionRepository.save(existing);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteQuestion(Long id) {
        if (!questionRepository.existsById(id)) {
            throw new RuntimeException("Question not found with id: " + id);
        }
        questionRepository.deleteById(id);
    }
}
