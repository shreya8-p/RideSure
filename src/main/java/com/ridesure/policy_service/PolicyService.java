package com.ridesure.policy_service;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PolicyService {

    private final PolicyRepository policyRepository;
    private final PremiumCalculator premiumCalculator;
    private final BillingClient billingClient;

    public PolicyService(PolicyRepository policyRepository, PremiumCalculator premiumCalculator,
                         BillingClient billingClient) {
        this.policyRepository = policyRepository;
        this.premiumCalculator = premiumCalculator;
        this.billingClient = billingClient;
    }

    @Transactional
    public Policy createQuote(CreateQuoteRequest request) {
        BigDecimal premium = premiumCalculator.calculate(request.vehicleValue());
        Policy policy = new Policy(request.customerName(), request.vehicleRegistration(),
                request.vehicleValue(), premium, request.startDate());
        return policyRepository.save(policy);
    }

    @Transactional(readOnly = true)
    public Policy getPolicy(UUID id) {
        return policyRepository.findById(id)
                .orElseThrow(() -> new PolicyNotFoundException(id));
    }

    @Transactional
    public Policy activate(UUID id) {
        Policy policy = getPolicy(id);
        policy.activate();
        billingClient.createInvoice(policy); // if this throws, the transaction rolls back
        return policy;
    }

    @Transactional
    public Policy cancel(UUID id) {
        Policy policy = getPolicy(id);
        policy.cancel();
        return policy;
    }
}