package com.example.bfhsql.config;

import com.example.bfhsql.model.GenerateWebhookResponse;
import com.example.bfhsql.service.WebhookService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupRunner implements CommandLineRunner {

    private final WebhookService webhookService;

    public StartupRunner(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @Override
    public void run(String... args) {
        // Step 1: Try to generate webhook
        GenerateWebhookResponse response = webhookService.generateWebhook();

        // Step 2: Always print SQL query
        if (response != null) {
            webhookService.submitFinalQuery(response.getWebhook(), response.getAccessToken());
        } else {
            System.out.println("⚠️ Webhook API not available, printing SQL query only...");
            webhookService.submitFinalQuery(null, null);
        }
    }
}
