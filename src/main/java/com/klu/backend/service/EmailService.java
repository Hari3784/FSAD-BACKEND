package com.klu.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public String sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("sathinagaharivenkatareddy@gmail.com");
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);
            System.out.println("Email successfully sent to: " + to);
            return "Email sent successfully";
        } catch (Exception e) {
            System.err.println("Failed to send email to " + to + ": " + e.getMessage());
            return "Failed to send email: " + e.getMessage();
        }
    }

    public void sendWelcomeEmail(String to, String name) {
        String subject = "Welcome to Virtual Art Gallery!";
        String body = String.format(
            "Dear %s,\n\nWelcome to the Virtual Art Gallery! We are excited to have you join our community.\n\n" +
            "You can now explore, wishlist, and purchase beautiful artworks from artists around the world.\n\n" +
            "Happy exploring!\nBest regards,\nThe Virtual Art Gallery Team",
            name
        );
        sendEmail(to, subject, body);
    }

    public void sendOrderConfirmationEmail(String to, String name, String artworkTitle, double amount) {
        String subject = "Order Confirmation - " + artworkTitle;
        String body = String.format(
            "Dear %s,\n\nThank you for your purchase! Your order for '%s' has been confirmed.\n\n" +
            "Order Details:\n" +
            "- Artwork: %s\n" +
            "- Amount Paid: ₹%.2f\n\n" +
            "We hope you enjoy your new piece of art!\n\n" +
            "Best regards,\nThe Virtual Art Gallery Team",
            name, artworkTitle, artworkTitle, amount
        );
        sendEmail(to, subject, body);
    }

    // Keep for compatibility
    public String sendEmail(String email) {
        return sendEmail(email, "Artwork Approved", "Your artwork has been approved!");
    }
}