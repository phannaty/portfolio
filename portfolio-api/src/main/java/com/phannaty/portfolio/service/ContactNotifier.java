package com.phannaty.portfolio.service;

import com.phannaty.portfolio.model.ContactMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Emails the site owner about a new contact message.
 *
 * Laravel equivalent: a queued notification (ShouldQueue). @Async runs it on
 * another thread, so the visitor doesn't wait for the mail server. The message
 * is already saved by then, so a failed email loses nothing.
 */
@Component
@Slf4j
public class ContactNotifier {

    private final JavaMailSender mailSender;
    private final String mailbox;

    public ContactNotifier(JavaMailSender mailSender,
                           @Value("${spring.mail.username:}") String mailbox) {
        this.mailSender = mailSender;
        this.mailbox = mailbox;
    }

    @Async
    public void notifyOwner(ContactMessage message) {
        if (mailbox.isBlank()) {
            log.warn("No email sent for contact message {}: MAIL_USERNAME is not set", message.getId());
            return;
        }
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(mailbox);
            mail.setTo(mailbox);
            mail.setReplyTo(message.getEmail());
            mail.setSubject("Portfolio message from " + message.getName().replaceAll("\\s+", " "));
            mail.setText("""
                    Name: %s
                    Email: %s

                    %s

                    Reply to this email to answer them.
                    """.formatted(message.getName(), message.getEmail(), message.getMessage()));
            mailSender.send(mail);
            log.info("Email sent for contact message {}", message.getId());
        } catch (RuntimeException e) {
            log.error("Email failed for contact message {}", message.getId(), e);
        }
    }
}
