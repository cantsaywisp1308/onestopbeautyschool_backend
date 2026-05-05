package com.example.OneStopBeautySchoolProject.services;

import com.example.OneStopBeautySchoolProject.models.*;
import com.example.OneStopBeautySchoolProject.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExamAttemptService {

    private final ExamAttemptRepository examAttemptRepository;
    private final ExamAnswerRepository examAnswerRepository;
    private final TopicAttemptRepository topicAttemptRepository;
    private final TopicAnswerRepository topicAnswerRepository;
    private final TopicRepository topicRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final ExamQuestionRepository examQuestionRepository;

    public ExamAttemptService(
            ExamAttemptRepository examAttemptRepository,
            ExamAnswerRepository examAnswerRepository,
            TopicAttemptRepository topicAttemptRepository,
            TopicAnswerRepository topicAnswerRepository,
            TopicRepository topicRepository,
            ExamRepository examRepository,
            QuestionRepository questionRepository,
            ExamQuestionRepository examQuestionRepository
    ) {
        this.examAttemptRepository = examAttemptRepository;
        this.examAnswerRepository = examAnswerRepository;
        this.topicAttemptRepository = topicAttemptRepository;
        this.topicAnswerRepository = topicAnswerRepository;
        this.topicRepository = topicRepository;
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.examQuestionRepository = examQuestionRepository;
    }

    @Transactional
    public TopicAttempt submitTopicAttempt(Long topicId, Map<Long, Long> answers, Account student) {
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new RuntimeException("Topic not found"));

        int totalQuestions = topicId != null ? questionRepository.findByTopicId(topicId).size() : 0;

        TopicAttempt attempt = TopicAttempt.builder()
                .student(student)
                .topic(topic)
                .startTime(LocalDateTime.now().minusMinutes(5))
                .submitTime(LocalDateTime.now())
                .answers(new ArrayList<>())
                .totalQuestions(totalQuestions)
                .build();

        int correctCount = 0;
        for (Map.Entry<Long, Long> entry : answers.entrySet()) {
            Long questionId = entry.getKey();
            Long selectedOptionId = entry.getValue();

            Question question = questionRepository.findById(questionId).orElse(null);
            if (question == null) continue;

            TopicAnswer ta = new TopicAnswer();
            ta.setTopicAttempt(attempt);
            ta.setQuestion(question);

            if (selectedOptionId != null) {
                QuestionOption selected = question.getOptions().stream()
                        .filter(o -> o.getId().equals(selectedOptionId))
                        .findFirst()
                        .orElse(null);
                ta.setSelectedOption(selected);
                if (selected != null && selected.getCorrect()) correctCount++;
            }
            attempt.getAnswers().add(ta);
        }

        attempt.setScore(correctCount);
        return topicAttemptRepository.save(attempt);
    }

    @Transactional
    public ExamAttempt startOrResumeExamAttempt(Long examId, Account student) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        ExamAttempt existing = examAttemptRepository.findFirstByStudentAndExamAndSubmitTimeIsNull(student, exam);
        if (existing != null) {
            return existing;
        }

        int totalQuestions = examQuestionRepository.countByExamId(examId);

        ExamAttempt newAttempt = ExamAttempt.builder()
                .student(student)
                .exam(exam)
                .startTime(LocalDateTime.now())
                .submitTime(null)
                .totalQuestions(totalQuestions)
                .answers(new ArrayList<>())
                .build();

        return examAttemptRepository.save(newAttempt);
    }

    @Transactional
    public ExamAttempt submitExamAttempt(Long examId, Map<Long, Long> answers, Account student) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        ExamAttempt attempt = examAttemptRepository.findFirstByStudentAndExamAndSubmitTimeIsNull(student, exam);
        
        if (attempt == null) {
            int totalQuestions = examQuestionRepository.countByExamId(examId);
            // If somehow not initialized, create one retroactively
            attempt = ExamAttempt.builder()
                    .student(student)
                    .exam(exam)
                    .startTime(LocalDateTime.now().minusMinutes(exam.getDurationMinutes() != null ? exam.getDurationMinutes() : 60))
                    .totalQuestions(totalQuestions)
                    .answers(new ArrayList<>())
                    .build();
        }

        attempt.setSubmitTime(LocalDateTime.now());

        int correctCount = 0;
        for (Map.Entry<Long, Long> entry : answers.entrySet()) {
            Long questionId = entry.getKey();
            Long selectedOptionId = entry.getValue();

            Question question = questionRepository.findById(questionId).orElse(null);
            if (question == null) continue;

            ExamAnswer ea = new ExamAnswer();
            ea.setExamAttempt(attempt);
            ea.setQuestion(question);

            if (selectedOptionId != null) {
                QuestionOption selected = question.getOptions().stream()
                        .filter(o -> o.getId().equals(selectedOptionId))
                        .findFirst()
                        .orElse(null);
                ea.setSelectedOption(selected);
                if (selected != null && selected.getCorrect()) correctCount++;
            }
            attempt.getAnswers().add(ea);
        }

        attempt.setScore(correctCount);
        return examAttemptRepository.save(attempt);
    }

    public List<ExamAttempt> getActiveExamAttempts(Account student) {
        return examAttemptRepository.findByStudentAndSubmitTimeIsNull(student);
    }

    public List<Object> getAllStudentHistory(Account student) {
        List<ExamAttempt> exams = examAttemptRepository.findByStudentAndSubmitTimeNotNullOrderBySubmitTimeDesc(student);
        List<TopicAttempt> topics = topicAttemptRepository.findByStudentOrderBySubmitTimeDesc(student);
        
        List<Object> all = new ArrayList<>();
        all.addAll(exams);
        all.addAll(topics);
        
        // Sort by submit time descending safely
        all.sort((a, b) -> {
            LocalDateTime tA = (a instanceof ExamAttempt) ? ((ExamAttempt)a).getSubmitTime() : ((TopicAttempt)a).getSubmitTime();
            LocalDateTime tB = (b instanceof ExamAttempt) ? ((ExamAttempt)b).getSubmitTime() : ((TopicAttempt)b).getSubmitTime();
            
            if (tA == null && tB == null) return 0;
            if (tA == null) return 1; // Push nulls to bottom
            if (tB == null) return -1;
            
            return tB.compareTo(tA);
        });
        
        return all;
    }
}
