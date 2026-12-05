package com.tekna.api.service;

/**
 * Service responsible for dispatching transactional system emails.
 */
public interface EmailService {

    /**
     * Sends initial login credentials with a randomly generated password to a newly created user.
     */
    void sendUserCredentialsEmail(String recipientEmail, String fullName, String roleName, String temporaryPassword);
}
