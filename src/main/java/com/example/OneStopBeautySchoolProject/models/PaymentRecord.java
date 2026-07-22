package com.example.OneStopBeautySchoolProject.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "payment_record", indexes = {
    @Index(name = "idx_payment_student", columnList = "student_id"),
    @Index(name = "idx_payment_date", columnList = "paymentDate")
})
@com.fasterxml.jackson.annotation.JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PaymentRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Account student;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false)
    private String pricingOptionName; // Saved as string for historical integrity if tier is deleted later

    @Column(nullable = false)
    private Double pricePaid;

    private Integer durationDays;

    @Column(nullable = false)
    private LocalDateTime paymentDate = LocalDateTime.now();

    private LocalDateTime expiryDate;

    private String stripeSessionId;

    @PrePersist
    protected void onCreate() {
        paymentDate = LocalDateTime.now();
    }
}
