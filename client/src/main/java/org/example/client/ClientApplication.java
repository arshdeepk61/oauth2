package org.example.client;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Client web application.
 *
 * <p>This is the app a user actually visits. It does not manage passwords itself;
 * instead it delegates authentication to the authorization server ("Sign in with ...").
 * After login it receives an access token, which it uses to call the resource server's
 * protected API on the user's behalf.
 *
 * Runs on port 8080 (see application.yml).
 */
@SpringBootApplication
public class ClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClientApplication.class, args);
    }
}
