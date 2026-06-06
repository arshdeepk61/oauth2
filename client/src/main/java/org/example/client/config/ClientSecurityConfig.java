package org.example.client.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestClient;

/**
 * Security configuration that turns this app into an OAuth2 Client.
 */
@Configuration
@EnableWebSecurity
public class ClientSecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests((authorize) -> authorize
                // Everything requires authentication, so the moment you open the app
                // you are sent through the OAuth2 login flow. Great for seeing it work.
                .anyRequest().authenticated()
            )
            // oauth2Login() = the interactive Authorization Code flow. Spring registers
            // the /oauth2/authorization/demo-client (start login) and
            // /login/oauth2/code/demo-client (redirect callback) endpoints for us, using
            // the registration in application.yml.
            .oauth2Login(Customizer.withDefaults())
            // oauth2Client() = stores the obtained access/refresh tokens so we can later
            // pull them out (via @RegisteredOAuth2AuthorizedClient) and call APIs.
            .oauth2Client(Customizer.withDefaults());

        return http.build();
    }

    /**
     * A plain {@link RestClient} used by the controller to call the resource server.
     * We attach the bearer token to the request manually so the mechanics are visible.
     */
    @Bean
    public RestClient restClient() {
        return RestClient.create();
    }
}
