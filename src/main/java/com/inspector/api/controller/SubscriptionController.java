package com.inspector.api.controller;

import com.inspector.domain.model.Subscription;
import com.inspector.domain.model.User;
import com.inspector.domain.repository.UserRepository;
import com.inspector.service.subscription.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final UserRepository userRepository;

    @GetMapping("/me")
    public ResponseEntity<Subscription> getMySubscription(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User springUser
    ) {
        User user = userRepository.findByEmail(springUser.getUsername()).orElseThrow();
        return ResponseEntity.ok(subscriptionService.getUserSubscription(user));
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader
    ) {
        subscriptionService.processStripeWebhook(payload, sigHeader);
        return ResponseEntity.ok().build();
    }
}
