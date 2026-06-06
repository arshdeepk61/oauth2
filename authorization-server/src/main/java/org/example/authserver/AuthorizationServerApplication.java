package org.example.authserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Authorization Server.
 *
 * <p>This is the "identity provider" in our demo. Its jobs are:
 * <ul>
 *   <li>Authenticate the end user (it shows the login form).</li>
 *   <li>Ask the user to consent to the scopes the client requested.</li>
 *   <li>Issue an authorization code, then exchange it for tokens.</li>
 *   <li>Sign the JWT access tokens and publish the public key so resource
 *       servers can verify them (the JWKS endpoint).</li>
 * </ul>
 *
 * Runs on port 9000 (see application.yml).
 */
@SpringBootApplication
public class AuthorizationServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthorizationServerApplication.class, args);
    }
}
