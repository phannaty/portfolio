package com.phannaty.portfolio.service;

import com.phannaty.portfolio.dto.ContactRequest;
import com.phannaty.portfolio.dto.ContactResponse;
import com.phannaty.portfolio.model.ContactMessage;
import com.phannaty.portfolio.repository.ContactMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Persists contact form submissions so they aren't lost between log rotations.
 * The owner is then told by email.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ContactService {

    private final ContactMessageRepository contactMessageRepository;
    private final ContactNotifier contactNotifier;

    public ContactResponse send(ContactRequest request) {
        ContactMessage saved = contactMessageRepository.save(ContactMessage.builder()
                .name(request.getName())
                .email(request.getEmail())
                .message(request.getMessage())
                .build());

        log.info("Contact form received — from: {} <{}>", request.getName(), request.getEmail());

        contactNotifier.notifyOwner(saved);

        return ContactResponse.builder()
                .success(true)
                .message("Thank you, " + request.getName() + "! Your message has been received.")
                .build();
    }
}
