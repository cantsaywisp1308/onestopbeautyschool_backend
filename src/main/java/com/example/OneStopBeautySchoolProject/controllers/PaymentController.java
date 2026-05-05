package com.example.OneStopBeautySchoolProject.controllers;

import com.example.OneStopBeautySchoolProject.models.Account;
import com.example.OneStopBeautySchoolProject.models.Course;
import com.example.OneStopBeautySchoolProject.models.Enrollment;
import com.example.OneStopBeautySchoolProject.repositories.AccountRepository;
import com.example.OneStopBeautySchoolProject.repositories.CourseRepository;
import com.example.OneStopBeautySchoolProject.services.EnrollmentService;
import com.example.OneStopBeautySchoolProject.services.StripeService;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final StripeService stripeService;
    private final CourseRepository courseRepository;
    private final AccountRepository accountRepository;
    private final EnrollmentService enrollmentService;

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    @PostMapping("/create-checkout-session")
    public ResponseEntity<Map<String, String>> createCheckoutSession(@RequestBody Map<String, Long> request, Authentication authentication) {
        try {
            Long courseId = request.get("courseId");
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new RuntimeException("Course not found"));

            String studentEmail = authentication.getName(); // Usually email or username
            // Find account to get actual email if username is different
            Account account = accountRepository.findByUsername(studentEmail)
                    .orElseThrow(() -> new RuntimeException("Student not found"));

            String checkoutUrl = stripeService.createCheckoutSession(
                    course.getId(),
                    course.getTitle(),
                    course.getPrice(),
                    account.getEmail()
            );

            return ResponseEntity.ok(Map.of("url", checkoutUrl));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(@RequestBody String payload, @RequestHeader("Stripe-Signature") String sigHeader) {
        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
            System.out.println("WEBHOOK RECEIVED: " + event.getType()); // This will show every event
        } catch (Exception e) {
            System.err.println("WEBHOOK ERROR: " + e.getMessage());
            return ResponseEntity.badRequest().body("Webhook error: " + e.getMessage());
        }

        if ("checkout.session.completed".equals(event.getType())) {
            EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
            Session session = null;
            if (dataObjectDeserializer.getObject().isPresent()) {
                session = (Session) dataObjectDeserializer.getObject().get();
            } else {
                // Fallback: If deserializer fails, use GSON on the event data directly
                System.out.println("WARNING: Using GSON fallback for session");
                session = com.stripe.net.ApiResource.GSON.fromJson(
                    event.getData().getObject().toJson(), 
                    Session.class
                );
            }

            if (session != null) {
                handleSuccessfulPayment(session);
            } else {
                System.out.println("ERROR: Could not deserialize Stripe Session!");
            }
        }

        return ResponseEntity.ok("Success");
    }

    private void handleSuccessfulPayment(Session session) {
        System.out.println("DEBUG: Webhook received session: " + session.getId());
        
        String courseIdStr = session.getMetadata().get("courseId");
        String studentEmail = session.getMetadata().get("studentEmail");

        System.out.println("DEBUG: Metadata - courseId: " + courseIdStr + ", email: " + studentEmail);

        if (courseIdStr != null && studentEmail != null) {
            try {
                Long courseId = Long.parseLong(courseIdStr);
                
                Course course = courseRepository.findById(courseId).orElse(null);
                Account student = accountRepository.findByEmail(studentEmail).orElse(null);

                if (course == null) System.out.println("ERROR: Course not found for ID: " + courseId);
                if (student == null) System.out.println("ERROR: Student not found for Email: " + studentEmail);

                if (course != null && student != null) {
                    Enrollment enrollment = new Enrollment();
                    enrollment.setCourse(course);
                    enrollment.setStudent(student);
                    enrollment.setStatus("ACTIVE");
                    
                    enrollmentService.enrollStudent(enrollment);
                    System.out.println("SUCCESS: Enrolled " + studentEmail + " in course " + course.getTitle());
                }
            } catch (Exception e) {
                System.out.println("ERROR: Failed to process enrollment: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.out.println("ERROR: Missing metadata in Stripe session!");
        }
    }
}
