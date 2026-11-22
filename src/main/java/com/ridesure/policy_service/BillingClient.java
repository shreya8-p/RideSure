package com.ridesure.policy_service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class BillingClient {

    private final RestClient restClient;

    public BillingClient(@Value("${billing.url:http://localhost:8090}") String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    public void createInvoice(Policy policy) {
        InvoiceRequest body = new InvoiceRequest(policy.getId(), policy.getPolicyNumber(), policy.getPremium());
        try {
            restClient.post()
                    .uri("/api/invoices")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new BillingUnavailableException("Billing service is unavailable, please try again later");
        }
    }

    private record InvoiceRequest(UUID policyId, String policyNumber, BigDecimal amount) {
    }
}