package com.example.OneStopBeautySchoolProject.services;

import com.example.OneStopBeautySchoolProject.models.Exam;
import com.example.OneStopBeautySchoolProject.models.ExamQuestion;
import com.example.OneStopBeautySchoolProject.models.Question;
import com.example.OneStopBeautySchoolProject.repositories.ExamQuestionRepository;
import com.example.OneStopBeautySchoolProject.repositories.ExamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamService {

    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final QuestionService questionService;

    // Public reads
    @Transactional(readOnly = true)
    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Exam getExamById(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found with id: " + id));
    }

    // This method easily fetches exactly which questions belong to the requested
    // exam!
    @Transactional(readOnly = true)
    public List<Question> getQuestionsForExam(Long examId) {
        Exam exam = getExamById(examId);
        // Extracts the actual Question out of the ExamQuestion join table wrapper
        return exam.getQuestions().stream()
                .map(ExamQuestion::getQuestion)
                .collect(Collectors.toList());
    }

    // Admin Modifications
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Exam createExam(Exam exam) {
        return examRepository.save(exam);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Exam updateExam(Long id, Exam updatedData) {
        Exam existing = getExamById(id);
        existing.setName(updatedData.getName());
        existing.setDescription(updatedData.getDescription());
        existing.setDurationMinutes(updatedData.getDurationMinutes());
        existing.setPassingScorePercent(updatedData.getPassingScorePercent());
        existing.setCourses(updatedData.getCourses());
        return examRepository.save(existing);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteExam(Long id) {
        examRepository.deleteById(id);
    }

    // Helper: Build the bridge between Exam and Question
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void addQuestionToExam(Long examId, Long questionId) {
        Exam exam = getExamById(examId);
        Question question = questionService.getQuestionById(questionId);

        // Check if already exists to prevent duplication
        boolean alreadyExists = exam.getQuestions().stream()
                .anyMatch(eq -> eq.getQuestion().getId().equals(questionId));

        if (!alreadyExists) {
            ExamQuestion examQuestion = new ExamQuestion();
            examQuestion.setExam(exam);
            examQuestion.setQuestion(question);

            exam.getQuestions().add(examQuestion);
            examRepository.save(exam);
        }
    }

    // Helper: Remove the bridge between Exam and Question
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void removeQuestionFromExam(Long examId, Long questionId) {
        Exam exam = getExamById(examId);
        exam.getQuestions().removeIf(eq -> eq.getQuestion().getId().equals(questionId));
        examRepository.save(exam);
    }
}
