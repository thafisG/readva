package com.readva.api.plus.web;

import com.readva.api.plus.application.PlusInterestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/plus/requests")
public class PlusInterestController {
    private final PlusInterestService plusInterestService;

    public PlusInterestController(PlusInterestService plusInterestService) {
        this.plusInterestService = plusInterestService;
    }

    @PostMapping
    public void submit(@Valid @RequestBody PlusInterestRequest request, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        plusInterestService.submit(authentication.getName(), request);
    }
}
