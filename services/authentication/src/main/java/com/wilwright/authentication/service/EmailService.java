package com.wilwright.authentication.service;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import com.wilwright.authentication.EnvironmentConfig;
import com.wilwright.authentication.Logger;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendEmail(String to, String subject, String html) {
        Logger.debug(String.format("Sending email to %s: %s", to, subject));

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
    
            helper.setTo(to);
            helper.setFrom(EnvironmentConfig.getEmailServiceAddress());
            helper.setSubject(subject);
            helper.setText(html);
            
            mailSender.send(mimeMessage);
        } catch (MessagingException e) {
            Logger.warn("Failed to send email: " + e.getMessage());
        }
    }

    public String getEmailUrl(String path) {
        return getEmailUrl(path, null, null);
    }
    public String getEmailUrl(String path, String queryName, String queryParam) {
        UriComponentsBuilder builder = ServletUriComponentsBuilder
            .fromUriString(EnvironmentConfig.getEmailLinkRoute())
            .path(path);

        if (queryName != null && queryParam != null) {
            builder.queryParam(queryName, queryParam);
        }

        return builder.toUriString();
    }
}
