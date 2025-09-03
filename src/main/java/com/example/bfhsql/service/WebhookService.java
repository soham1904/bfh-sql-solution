package com.example.bfhsql.service;

import com.example.bfhsql.model.GenerateWebhookResponse;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class WebhookService {

    private final RestTemplate restTemplate = new RestTemplate();

    // Step 1: Generate Webhook
    public GenerateWebhookResponse generateWebhook() {
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "Your Name");
        requestBody.put("regNo", "REG12346"); // <-- replace with your regNo
        requestBody.put("email", "you@example.com"); // <-- replace with your email

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<GenerateWebhookResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, GenerateWebhookResponse.class);
            return response.getBody();
        } catch (Exception ex) {
            System.out.println("⚠️ Failed to generate webhook: " + ex.getMessage());
            return null;
        }
    }

    // Step 2: Submit final SQL query
    public void submitFinalQuery(String webhook, String accessToken) {
        String finalQuery = "SELECT e1.EMP_ID, " +
                "e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME, " +
                "COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT " +
                "FROM EMPLOYEE e1 " +
                "JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID " +
                "LEFT JOIN EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT " +
                "AND e2.DOB > e1.DOB " +
                "GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME " +
                "ORDER BY e1.EMP_ID DESC;";

        // Always print locally
        System.out.println("\n✅ Final SQL Query:\n" + finalQuery + "\n");

        if (webhook == null || accessToken == null) {
            System.out.println("⚠️ Skipping webhook submission since API failed.");
            return;
        }

        try {
            Map<String, String> body = new HashMap<>();
            body.put("finalQuery", finalQuery);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(webhook, entity, String.class);
            System.out.println("Response from webhook: " + response.getBody());
        } catch (Exception ex) {
            System.out.println("⚠️ Failed to submit query to webhook: " + ex.getMessage());
        }
    }
}
