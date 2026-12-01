package com.crumbandco.service;

import com.crumbandco.dto.ContactRequest;
import com.crumbandco.dto.ContactResponse;
import com.crumbandco.model.ContactMessage;
import com.crumbandco.repository.ContactMessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContactService {

    private final ContactMessageRepository contactMessageRepository;

    public ContactService(ContactMessageRepository contactMessageRepository) {
        this.contactMessageRepository = contactMessageRepository;
    }

    /**
     * Saves the contact form submission to the database. The returned
     * reference id is the saved row id, so a success response always means
     * the message really reached the backend.
     */
    @Transactional
    public ContactResponse submit(ContactRequest request) {
        ContactMessage saved = contactMessageRepository.save(new ContactMessage(
                request.fullName().trim(),
                request.email().trim(),
                request.phone() == null || request.phone().isBlank() ? null : request.phone().trim(),
                request.subject().trim(),
                request.message().trim()
        ));
        return new ContactResponse(saved.getId(),
                "Thank you! Your message has been received. We will reply soon.");
    }
}
