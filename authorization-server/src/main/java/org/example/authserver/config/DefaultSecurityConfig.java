package org.example.authserver.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Filter chain #2 and the end-user account store.
 *
 * <p>The authorization server still needs to authenticate the actual human. This
 * chain handles every request that is NOT an OAuth2 protocol endpoint — most
 * importantly the {@code /login} page — using a classic username/password form.
 */
@Configuration
@EnableWebSecurity
public class DefaultSecurityConfig {

    @Bean
    @Order(2)
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests((authorize) -> authorize
                .anyRequest().authenticated()
            )
            // Spring Security renders a default login page at /login for us.
            .formLogin(Customizer.withDefaults());

        return http.build();
    }

    /**
     * The end users who can log in. In-memory and intentionally simple.
     *
     * <p>The "{noop}" prefix on the password tells Spring Security the password is
     * stored with NO hashing (plain text). This is for demos only — in production you
     * would store BCrypt-hashed passwords, e.g. "{bcrypt}$2a$10$...".
     *
     * <p>Login with: <b>user / password</b>
     */
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user = User.withUsername("user")
            .password("{noop}password")
            .roles("USER")
            .build();
        return new InMemoryUserDetailsManager(user);
    }
}
