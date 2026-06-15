package com.phannaty.portfolio.service;

import com.phannaty.portfolio.dto.ContactRequest;
import com.phannaty.portfolio.dto.ContactResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * For now, this logs the contact message.
 * In a real app you'd send an email here (Spring Mail / SendGrid).
 * Phase 5 (deploy) is a good time to wire up email sending.
 */
@Service
@Slf4j
public class ContactService {

    public ContactResponse send(ContactRequest request) {
        // Log the contact message — replace with email sending later
        log.info("Contact form received — from: {} <{}>, message: {}",
                request.getName(), request.getEmail(), request.getMessage());

        return ContactResponse.builder()
                .success(true)
                .message("Thank you, " + request.getName() + "! Your message has been received.")
                .build();
    }
}
