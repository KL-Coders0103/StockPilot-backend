package com.stockpilot.common.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;

    public void sendPasswordReset(String to, String resetToken) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(from);
        msg.setTo(to);
        msg.setSubject("StockPilot — Password Reset");
        msg.setText(
            "Hello,\n\n" +
            "You requested a password reset.\n\n" +
            "Click the link below to reset your password:\n" +
            "https://your-frontend-url/reset-password?token=" + resetToken + "\n\n" +
            "This link expires in 1 hour.\n\n" +
            "If you didn't request this, ignore this email.\n\n" +
            "— StockPilot Team"
        );
        mailSender.send(msg);
    }
}