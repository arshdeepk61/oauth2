package org.example.resourceserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Resource Server.
 *
 * <p>This represents your protected API. It does NOT know how to log users in and it
 * holds no passwords. It only trusts JWT access tokens that were signed by the
 * authorization server. Every incoming request must carry a valid
 * {@code Authorization: Bearer <jwt>} header.
 *
 * Runs on port 8090 (see application.yml).
 */
@SpringBootApplication
public class ResourceServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResourceServerApplication.class, args);
    }
}
