package com.example.OneStopBeautySchoolProject.services;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @org.springframework.beans.factory.annotation.Value("${spring.mail.username}")
    private String fromEmail;

    public void sendEnrollmentConfirmation(String toEmail, String studentName, String courseName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Welcome to " + courseName + "!");
            
            String htmlContent = "<h1>Hello, " + studentName + "!</h1>" +
                    "<p>You have been successfully enrolled in <strong>" + courseName + "</strong>.</p>" +
                    "<p>Log in now to start your beauty journey!</p>" +
                    "<br>" +
                    "<p>Best regards,<br>OneStop Beauty School Team</p>";
            
            helper.setText(htmlContent, true);
            mailSender.send(message);
            
            System.out.println("Enrollment email sent successfully to: " + toEmail);
        } catch (Exception e) {
            System.err.println("CRITICAL: Failed to send enrollment email to " + toEmail);
            e.printStackTrace(); // This will show the exact reason in the console
        }
    }
}
