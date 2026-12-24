
package com.stockpilot.common.service;

import java.util.Map;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Service
public class EmailService {

    private final RestClient restClient;

    @Value("${sendliberty.api-key}")
    private String apiKey;

    @Value("${sendliberty.from}")
    private String from;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public EmailService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://sendliberty.com")
                .build();
    }

    public void sendPasswordReset(String to, String resetToken) {

        String baseUrl = frontendUrl.replaceAll("/+$", "");

        String resetLink = baseUrl
                + "/reset-password?token=" + resetToken;

        String subject = "StockPilot - Password Reset";

        String text = """
                Hello,

                You requested a password reset for your StockPilot account.

                Click the link below to reset your password:

                %s

                This link expires in 1 hour.

                If you didn't request this password reset, please ignore this email.

                Regards,
                StockPilot Team
                """.formatted(resetLink);

        String html = """
                <!DOCTYPE html>
                <html>
                <body style="font-family: Arial, sans-serif; color: #2A0E00;">
                    <h2>StockPilot Password Reset</h2>

                    <p>Hello,</p>

                    <p>You requested a password reset for your StockPilot account.</p>

                    <p>
                        Click the button below to reset your password.
                    </p>

                    <p>
                        <a href="%s"
                           style="background:#FF6A00;color:white;
                           padding:12px 22px;text-decoration:none;
                           border-radius:6px;display:inline-block;">
                            Reset Password
                        </a>
                    </p>

                    <p>This link expires in 1 hour.</p>

                    <p>If you didn't request this, please ignore this email.</p>

                    <p>Regards,<br/>StockPilot Team</p>
                </body>
                </html>
                """.formatted(resetLink);

        Map<String, Object> requestBody = Map.of(
                "from", from,
                "to", to,
                "subject", subject,
                "text", text,
                "html", html
        );

        try {
            restClient.post()
                    .uri("/api/send")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .toBodilessEntity();

            log.info("Password reset email sent successfully to {}", to);

        } catch (RestClientException ex) {

            log.error("Sendliberty email delivery failed. Recipient: {}",
                    to, ex);

            throw new IllegalStateException(
                    "Unable to send password reset email.", ex);
        }
    }
}
