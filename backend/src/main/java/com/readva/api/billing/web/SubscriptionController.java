package com.readva.api.billing.web;

import com.readva.api.auth.application.ReaderAccessService;
import com.readva.api.billing.application.SubscriptionAccessService;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/readers/{readerId}/subscription")
public class SubscriptionController {
    private final ReaderAccessService readerAccessService;
    private final SubscriptionAccessService subscriptionAccessService;

    public SubscriptionController(
            ReaderAccessService readerAccessService,
            SubscriptionAccessService subscriptionAccessService) {
        this.readerAccessService = readerAccessService;
        this.subscriptionAccessService = subscriptionAccessService;
    }

    @GetMapping
    public SubscriptionAccessService.SubscriptionAccess get(
            @PathVariable UUID readerId, Authentication authentication) {
        readerAccessService.requireOwner(readerId, authentication);
        return subscriptionAccessService.getAccess(readerId);
    }
}
