package com.example.OneStopBeautySchoolProject.models;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@com.fasterxml.jackson.annotation.JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CoursePricingOption {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    @JsonBackReference(value = "course-pricing")
    private Course course;

    @Column(nullable = false)
    private String name; // e.g., "7-Day Access Pass"

    @Column(nullable = false)
    private Double price; // e.g., 7.00

    @Column(nullable = false)
    private Integer durationDays; // e.g., 7
}
