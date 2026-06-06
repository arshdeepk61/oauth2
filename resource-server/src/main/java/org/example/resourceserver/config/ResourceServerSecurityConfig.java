package org.example.resourceserver.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration that turns this app into an OAuth2 Resource Server.
 */
@Configuration
@EnableWebSecurity
public class ResourceServerSecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests((authorize) -> authorize
                // To call /api/**, the JWT must contain the "read" scope.
                // Spring maps each scope in the token's "scope" claim to an authority
                // named "SCOPE_<scope>", so "read" becomes "SCOPE_read".
                .requestMatchers("/api/**").hasAuthority("SCOPE_read")
                .anyRequest().authenticated()
            )
            // Enable JWT-based resource server support. The actual issuer / public-key
            // location comes from application.yml (spring.security.oauth2.resourceserver).
            // On startup Spring fetches the JWKS from the authorization server and uses
            // it to verify the signature of every incoming token.
            .oauth2ResourceServer((oauth2) -> oauth2.jwt(Customizer.withDefaults()))
            // A resource server is stateless: it authenticates each request purely from
            // the token, so there is no server-side session and no CSRF cookie needed.
            .sessionManagement((session) -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf((csrf) -> csrf.disable());

        return http.build();
    }
}
