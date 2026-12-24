package com.stockpilot.common.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;
    
    @Value("${app.frontend-url}")
    private String frontendUrl;

    public void sendPasswordReset(String to, String resetToken) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(to);
            msg.setSubject("StockPilot — Password Reset");

            msg.setText(
                "Hello,\n\n" +
                "You requested a password reset.\n\n" +
                frontendUrl + "/reset-password?token=" + resetToken +
                "\n\nThis link expires in 1 hour."
            );

            mailSender.send(msg);

            log.info("Password reset email sent successfully");

        } catch (Exception ex) {
            log.error("Password reset email delivery failed", ex);
            throw ex;
        }
    }
}