package com.readva.api.billing.web;

import com.readva.api.auth.application.ReaderAccessService;
import com.readva.api.billing.application.SubscriptionCheckoutService;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/readers/{readerId}/subscription")
@ConditionalOnProperty(prefix = "readva.billing", name = "enabled", havingValue = "true")
public class SubscriptionCheckoutController {
    private final ReaderAccessService readerAccessService;
    private final SubscriptionCheckoutService checkoutService;

    public SubscriptionCheckoutController(
            ReaderAccessService readerAccessService, SubscriptionCheckoutService checkoutService) {
        this.readerAccessService = readerAccessService;
        this.checkoutService = checkoutService;
    }

    public record CheckoutResponse(String checkoutUrl) {}

    @PostMapping("/checkout")
    public CheckoutResponse checkout(@PathVariable UUID readerId, Authentication authentication) {
        readerAccessService.requireOwner(readerId, authentication);
        return new CheckoutResponse(checkoutService.start(readerId, authentication.getName()));
    }
}
