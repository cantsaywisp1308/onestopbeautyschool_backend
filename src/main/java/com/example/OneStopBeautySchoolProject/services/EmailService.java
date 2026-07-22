package com.example.OneStopBeautySchoolProject.services;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${client.base.url:http://localhost:3000}")
    private String clientBaseUrl;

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

    public void sendPasswordResetEmail(String toEmail, String token) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Reset Your Password - OneStop Beauty School");
            
            String resetUrl = clientBaseUrl + "/login/reset-password?token=" + token;

            String htmlContent = "<h1>Password Reset Request</h1>" +
                    "<p>We received a request to reset your password. Click the link below to set a new password:</p>" +
                    "<p><a href=\"" + resetUrl + "\" style=\"display: inline-block; padding: 10px 20px; background-color: #e2b714; color: #000; text-decoration: none; border-radius: 5px; font-weight: bold;\">Reset Password</a></p>" +
                    "<p>If you didn't request a password reset, please ignore this email.</p>" +
                    "<p>This link is valid for 15 minutes.</p>" +
                    "<br>" +
                    "<p>Best regards,<br>OneStop Beauty School Team</p>";
            
            helper.setText(htmlContent, true);
            mailSender.send(message);
            
            System.out.println("Password reset email sent successfully to: " + toEmail);
        } catch (Exception e) {
            System.err.println("CRITICAL: Failed to send password reset email to " + toEmail);
            e.printStackTrace();
        }
    }

    public void sendExpirationWarningEmail(String toEmail, String studentName, String courseName, int daysLeft) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Your Access to " + courseName + " is Ending Soon!");

            String htmlContent = "<h1>Hello, " + studentName + "!</h1>" +
                    "<p>This is a friendly reminder that your access pass to <strong>" + courseName + "</strong> is ending in <strong>" + daysLeft + " days</strong>.</p>" +
                    "<p>To keep learning and prevent losing access to your materials, you can extend your pass at any time from your dashboard.</p>" +
                    "<br>" +
                    "<p>Best regards,<br>OneStop Beauty School Team</p>";

            helper.setText(htmlContent, true);
            mailSender.send(message);

            System.out.println("Expiration warning email sent successfully to: " + toEmail);
        } catch (Exception e) {
            System.err.println("CRITICAL: Failed to send expiration warning email to " + toEmail);
            e.printStackTrace();
        }
    }

    public void sendExpiredEmail(String toEmail, String studentName, String courseName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Your Access to " + courseName + " Has Expired");

            String htmlContent = "<h1>Your course pass has expired</h1>" +
                    "<p>Hello, " + studentName + ",</p>" +
                    "<p>We hope you enjoyed studying <strong>" + courseName + "</strong>! Your current access pass has run out.</p>" +
                    "<p>Don't worry—<strong>all your study history, course progress, and exam grades have been securely saved</strong>. Whenever you are ready to resume, just visit your dashboard and pick a new pass to renew your access instantly.</p>" +
                    "<br>" +
                    "<p>Best regards,<br>OneStop Beauty School Team</p>";

            helper.setText(htmlContent, true);
            mailSender.send(message);

            System.out.println("Expiration notification email sent successfully to: " + toEmail);
        } catch (Exception e) {
            System.err.println("CRITICAL: Failed to send expiration email to " + toEmail);
            e.printStackTrace();
        }
    }
}
