package com.example.OneStopBeautySchoolProject.controllers;

import com.example.OneStopBeautySchoolProject.models.Account;
import com.example.OneStopBeautySchoolProject.models.Course;
import com.example.OneStopBeautySchoolProject.repositories.AccountRepository;
import com.example.OneStopBeautySchoolProject.services.CourseService;
import com.example.OneStopBeautySchoolProject.services.EnrollmentService;
import com.example.OneStopBeautySchoolProject.services.StripeService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class PaymentController {

    private final StripeService stripeService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final AccountRepository accountRepository;
    private final com.example.OneStopBeautySchoolProject.repositories.CoursePricingOptionRepository pricingOptionRepository;
    private final com.example.OneStopBeautySchoolProject.repositories.PaymentRecordRepository paymentRecordRepository;

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    @GetMapping("/my-history")
    public ResponseEntity<org.springframework.data.domain.Page<com.example.OneStopBeautySchoolProject.models.PaymentRecord>> getMyHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        String username = authentication.getName();
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);
        return ResponseEntity.ok(paymentRecordRepository.findByStudent_UsernameOrderByPaymentDateDesc(username, pageable));
    }

    @GetMapping("/admin/history")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<org.springframework.data.domain.Page<com.example.OneStopBeautySchoolProject.models.PaymentRecord>> getAdminHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);
        return ResponseEntity.ok(paymentRecordRepository.findAllByOrderByPaymentDateDesc(pageable));
    }

    @PostMapping("/create-checkout-session")
    public ResponseEntity<Map<String, String>> createCheckoutSession(
            @RequestParam Long courseId,
            @RequestParam(required = false) Long pricingOptionId,
            Authentication authentication) {
        try {
            Course course = courseService.getCourseById(courseId);
            String username = authentication.getName();
            Account account = accountRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            double price = course.getPrice();
            String title = course.getTitle();

            if (pricingOptionId != null) {
                com.example.OneStopBeautySchoolProject.models.CoursePricingOption option = 
                    pricingOptionRepository.findById(pricingOptionId)
                        .orElseThrow(() -> new RuntimeException("Pricing option not found"));
                if (!option.getCourse().getId().equals(courseId)) {
                    throw new RuntimeException("Pricing option does not belong to the selected course");
                }
                price = option.getPrice();
                title = course.getTitle() + " - " + option.getName();
            }

            String checkoutUrl = stripeService.createCheckoutSession(
                    course.getId(),
                    title,
                    price,
                    account.getEmail(),
                    pricingOptionId
            );

            Map<String, String> response = new HashMap<>();
            response.put("url", checkoutUrl);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    @GetMapping("/verify-session")
    public ResponseEntity<String> verifySession(@RequestParam String sessionId) {
        try {
            Session session = Session.retrieve(sessionId);
            
            if ("complete".equals(session.getStatus()) || "paid".equals(session.getPaymentStatus())) {
                String courseIdStr = session.getMetadata().get("courseId");
                String studentEmail = session.getMetadata().get("studentEmail");
                String pricingOptionIdStr = session.getMetadata().get("pricingOptionId");

                if (courseIdStr != null && studentEmail != null) {
                    Long courseId = Long.parseLong(courseIdStr);
                    Long pricingOptionId = pricingOptionIdStr != null ? Long.parseLong(pricingOptionIdStr) : null;
                    Double pricePaid = session.getAmountTotal() != null ? session.getAmountTotal() / 100.0 : 0.0;
                    
                    enrollmentService.enrollByEmail(courseId, studentEmail, pricePaid, sessionId, pricingOptionId);
                    return ResponseEntity.ok("Enrolled successfully via fallback verification.");
                }
            }
            return ResponseEntity.badRequest().body("Payment not completed or missing metadata.");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Verification failed: " + e.getMessage());
        }
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleStripeWebhook(@RequestBody String payload, @RequestHeader("Stripe-Signature") String sigHeader) {
        Event event;

        try {
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
        } catch (SignatureVerificationException e) {
            System.err.println("Webhook Signature Verification Failed!");
            return ResponseEntity.status(400).body("Invalid signature");
        }

        System.out.println("Received Stripe Webhook: " + event.getType());

        if ("checkout.session.completed".equals(event.getType())) {
            Session session = null;
            var dataObjectDeserializer = event.getDataObjectDeserializer();
            
            if (dataObjectDeserializer.getObject().isPresent()) {
                session = (Session) dataObjectDeserializer.getObject().get();
            } else {
                // Fallback: Try manual parsing if the deserializer fails (common with version mismatches)
                System.out.println("Standard deserializer failed, trying fallback GSON parsing...");
                try {
                    // event.getData().getObject() returns a Map-like structure in newer SDKs
                    String json = com.stripe.net.ApiResource.GSON.toJson(event.getData().getObject());
                    session = com.stripe.net.ApiResource.GSON.fromJson(json, Session.class);
                } catch (Exception e) {
                    System.err.println("Fallback parsing failed: " + e.getMessage());
                }
            }

            if (session != null) {
                String courseIdStr = session.getMetadata().get("courseId");
                String studentEmail = session.getMetadata().get("studentEmail");
                String pricingOptionIdStr = session.getMetadata().get("pricingOptionId");

                System.out.println("Checkout Completed! Course ID: " + courseIdStr + ", Email: " + studentEmail);

                if (courseIdStr != null && studentEmail != null) {
                    try {
                        Long courseId = Long.parseLong(courseIdStr);
                        Long pricingOptionId = pricingOptionIdStr != null ? Long.parseLong(pricingOptionIdStr) : null;
                        Double pricePaid = session.getAmountTotal() != null ? session.getAmountTotal() / 100.0 : 0.0;
                        String stripeSessionId = session.getId();
                        
                        enrollmentService.enrollByEmail(courseId, studentEmail, pricePaid, stripeSessionId, pricingOptionId);
                        System.out.println("Successfully enrolled student: " + studentEmail + " in course: " + courseId);
                    } catch (Exception e) {
                        System.err.println("CRITICAL Enrollment Error: " + e.getMessage());
                        e.printStackTrace();
                        return ResponseEntity.status(500).body("Enrollment failed: " + e.getMessage());
                    }
                } else {
                    System.err.println("Webhook Error: Missing metadata in session (courseId or studentEmail). Check createCheckoutSession logic.");
                }
            } else {
                System.err.println("Webhook Error: Unable to deserialize session object even with fallback.");
                // Log the raw data so we can see what Stripe sent
                System.out.println("Raw Event Data: " + event.getData().getObject());
            }
        }

        return ResponseEntity.ok("Success");
    }
}
