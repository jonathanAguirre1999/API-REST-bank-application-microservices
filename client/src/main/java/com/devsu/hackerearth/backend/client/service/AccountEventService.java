package com.devsu.hackerearth.backend.client.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AccountEventService {

    private final RestTemplate restTemplate;

    public AccountEventService() {
        this.restTemplate = new RestTemplate();
    }

    @Async
    public void notifyClientDeletion(Long clientId) {
        try {
            String accountServiceUrl = "http://localhost:8000/api/accounts/client/" + clientId;
            restTemplate.delete(accountServiceUrl);
            System.out.println("Async notification sent to microservice for client " + clientId);
        } catch (Exception e) {
            System.err.println("Failed to send notification: " + e.getMessage());
        }
    }
}