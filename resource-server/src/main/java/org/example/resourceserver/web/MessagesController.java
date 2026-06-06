package org.example.resourceserver.web;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The protected API.
 *
 * <p>By the time a request reaches this controller, the security filter chain has
 * already verified the JWT and confirmed it carries the "read" scope. So here we can
 * just focus on business logic — and, to make the demo tangible, we echo back a few
 * claims from the token so you can see who the caller is.
 */
@RestController
public class MessagesController {

    @GetMapping("/api/messages")
    public Map<String, Object> messages(@AuthenticationPrincipal Jwt jwt) {
        // "jwt" is the validated access token. Its claims are available to us.
        return Map.of(
            "caller", jwt.getSubject(),                 // "sub" claim: which user the token represents
            "scopes", jwt.getClaimAsStringList("scope"),// the granted scopes
            "messages", List.of(
                "Hello from the protected resource server!",
                "If you can read this, your JWT was valid and had the 'read' scope."
            )
        );
    }
}
