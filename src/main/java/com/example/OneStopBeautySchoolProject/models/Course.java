package com.example.OneStopBeautySchoolProject.models;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@com.fasterxml.jackson.annotation.JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    private String thumbnailUrl;
    
    private Double price = 0.0;

    private boolean published = false;


    @JsonManagedReference
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CourseLesson> courseLessons = new ArrayList<>();
    
    @com.fasterxml.jackson.annotation.JsonManagedReference(value = "course-pricing")
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CoursePricingOption> pricingOptions = new ArrayList<>();
    
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"courses", "questions"})
    @ManyToMany
    @JoinTable(
        name = "course_exams",
        joinColumns = @JoinColumn(name = "course_id"),
        inverseJoinColumns = @JoinColumn(name = "exam_id")
    )
    private List<Exam> exams = new ArrayList<>();

    @JsonManagedReference
    @OneToMany(mappedBy = "course")
    private List<Topic> topics = new ArrayList<>();
}
