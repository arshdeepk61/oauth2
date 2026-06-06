package org.example.client.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClient;

/**
 * The client's web pages.
 */
@Controller
public class HomeController {

    private final RestClient restClient;

    public HomeController(RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Landing page. By the time we get here the user has already logged in (the
     * security config requires authentication for every request). The
     * {@link OidcUser} is the authenticated user, built from the OIDC ID token.
     */
    @GetMapping("/")
    public String index(@AuthenticationPrincipal OidcUser user, Model model) {
        model.addAttribute("username", user.getPreferredUsername() != null
            ? user.getPreferredUsername() : user.getSubject());
        // The raw ID token claims — handy for seeing exactly what the auth server sent.
        model.addAttribute("claims", user.getClaims());
        return "index"; // renders templates/index.html
    }

    /**
     * Calls the protected resource server using the access token obtained during login.
     *
     * <p>{@code @RegisteredOAuth2AuthorizedClient("demo-client")} asks Spring Security
     * for the tokens that were granted for the "demo-client" registration. We then take
     * the access token and put it in the Authorization header — exactly what the
     * resource server expects.
     */
    @GetMapping("/messages")
    @ResponseBody
    public String messages(
            @RegisteredOAuth2AuthorizedClient("demo-client") OAuth2AuthorizedClient authorizedClient) {

        String accessToken = authorizedClient.getAccessToken().getTokenValue();

        return restClient.get()
            .uri("http://localhost:8090/api/messages")
            .header("Authorization", "Bearer " + accessToken)
            .retrieve()
            .body(String.class);
    }
}
