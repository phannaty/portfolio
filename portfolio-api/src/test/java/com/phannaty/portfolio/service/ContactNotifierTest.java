package com.phannaty.portfolio.service;

import com.phannaty.portfolio.model.ContactMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("Contact Notifier")
class ContactNotifierTest {

    private final JavaMailSender mailSender = mock(JavaMailSender.class);
    private final ContactMessage message = ContactMessage.builder()
            .id(7L).name("Dara\r\nBcc: x@example.com").email("dara@example.com").message("Hello").build();

    @Test
    @DisplayName("Sends to the owner, with replies going to the visitor")
    void notifyOwner_sendsEmail() {
        new ContactNotifier(mailSender, "owner@example.com").notifyOwner(message);

        ArgumentCaptor<SimpleMailMessage> sent = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(sent.capture());
        assertArrayEquals(new String[]{"owner@example.com"}, sent.getValue().getTo());
        assertEquals("dara@example.com", sent.getValue().getReplyTo());
        assertTrue(sent.getValue().getText().contains("Hello"));
        assertFalse(sent.getValue().getSubject().matches("(?s).*[\\r\\n].*"));
    }

    @Test
    @DisplayName("Skips the email when no mailbox is set")
    void notifyOwner_withoutMailbox_sendsNothing() {
        new ContactNotifier(mailSender, "").notifyOwner(message);
        verifyNoInteractions(mailSender);
    }

    @Test
    @DisplayName("A mail server failure doesn't reach the visitor")
    void notifyOwner_whenSendingFails_doesNotThrow() {
        doThrow(new MailSendException("down")).when(mailSender).send(any(SimpleMailMessage.class));
        assertDoesNotThrow(() -> new ContactNotifier(mailSender, "owner@example.com").notifyOwner(message));
    }
}
