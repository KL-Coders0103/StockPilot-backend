package com.stockpilot.common.service;

import com.resend.Resend;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.services.emails.model.CreateEmailResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    @Value("${resend.api-key}")
    private String apiKey;

    @Value("${resend.from-address}")
    private String fromAddress;

    @Value("${resend.from-name:StockPilot}")
    private String fromName;

    public void sendPasswordReset(String to, String resetToken) {
        Resend resend = new Resend(apiKey);

        String html = "<p>Hello,</p>"
            + "<p>You requested a password reset.</p>"
            + "<p><a href=\"https://your-frontend-url/reset-password?token=" + resetToken + "\">Reset Password</a></p>"
            + "<p>This link expires in 1 hour.</p>"
            + "<p>— StockPilot Team</p>";

        CreateEmailOptions params = CreateEmailOptions.builder()
            .from(fromName + " <" + fromAddress + ">")
            .to(to)
            .subject("StockPilot — Password Reset")
            .html(html)
            .build();

        try {
            CreateEmailResponse response = resend.emails().send(params);
            System.out.println("Email sent: " + response.getId());
        } catch (Exception e) {
            System.err.println("Email send failed: " + e.getMessage());
        }
    }
}