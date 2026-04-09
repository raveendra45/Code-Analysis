package com.inspector.service.subscription;

import com.inspector.domain.enums.SubscriptionPlan;
import com.inspector.domain.model.Subscription;
import com.inspector.domain.model.User;
import com.inspector.domain.repository.SubscriptionRepository;
import com.inspector.domain.repository.UserRepository;
import com.inspector.exception.InspectorException;
import com.inspector.exception.ResourceNotFoundException;
// import com.stripe.Stripe;
// import com.stripe.exception.SignatureVerificationException;
// import com.stripe.exception.StripeException;
// import com.stripe.model.Event;
// import com.stripe.model.checkout.Session;
// import com.stripe.net.Webhook;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

//    @Value("${app.stripe.api-key}")
//    private String stripeApiKey;
//
//    @Value("${app.stripe.webhook-secret}")
//    private String stripeWebhookSecret;
//
//    @PostConstruct
//    public void initStripe() {
//        Stripe.apiKey = stripeApiKey;
//    }

    public Subscription getUserSubscription(User user) {
        return subscriptionRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", user.getId().toString()));
    }

    @Transactional
    public void processStripeWebhook(String payload, String sigHeader) {
/*
        try {
            Event event = Webhook.constructEvent(payload, sigHeader, stripeWebhookSecret);

            switch (event.getType()) {
                case "checkout.session.completed":
                    Session session = (Session) event.getDataObjectDeserializer().getObject().orElse(null);
                    if (session != null) {
                        handleCheckoutCompleted(session);
                    }
                    break;
                case "customer.subscription.deleted":
                    // Handle cancellation logic here
                    log.info("Subscription cancelled webhook received");
                    break;
                case "invoice.payment_failed":
                    // Handle payment failure here
                    log.info("Payment failed webhook received");
                    break;
                default:
                    log.debug("Unhandled event type: {}", event.getType());
            }

        } catch (SignatureVerificationException e) {
            log.error("Invalid webhook signature", e);
            throw new InspectorException("Invalid webhook signature", HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("Error processing Stripe webhook", e);
            throw new InspectorException("Webhook processing failed", HttpStatus.INTERNAL_SERVER_ERROR);
        }
*/
    }

/*
    private void handleCheckoutCompleted(Session session) {
        String clientReferenceId = session.getClientReferenceId();
        if (clientReferenceId == null) {
            log.warn("Checkout completed but no clientReferenceId found.");
            return;
        }

        User user = userRepository.findById(java.util.UUID.fromString(clientReferenceId))
                .orElseThrow(() -> new ResourceNotFoundException("User", clientReferenceId));

        Subscription subscription = getUserSubscription(user);
        
        // MVP: Assume PRO plan. Production would map Stripe Price ID to Enum
        subscription.setPlan(SubscriptionPlan.PRO);
        subscription.setStripeCustomerId(session.getCustomer());
        subscription.setStripeSubscriptionId(session.getSubscription());
        subscription.setStatus("ACTIVE");
        subscription.setScansLimit(-1); // Unlimited
        subscription.setCurrentPeriodStart(Instant.now());
        subscription.setCurrentPeriodEnd(Instant.now().plus(30, ChronoUnit.DAYS));
        
        subscriptionRepository.save(subscription);
        log.info("Successfully provisioned PRO subscription for user: {}", user.getEmail());
    }
*/

    // Cron expression: Run at midnight on the 1st day of every month
    @Scheduled(cron = "0 0 0 1 * ?")
    @Transactional
    public void resetMonthlyScanCounts() {
        log.info("Running monthly scan count reset job...");
        List<Subscription> allSubs = subscriptionRepository.findAll();
        for (Subscription sub : allSubs) {
            sub.resetMonthlyUsage();
        }
        subscriptionRepository.saveAll(allSubs);
        log.info("Reset complete for {} subscriptions.", allSubs.size());
    }
}
