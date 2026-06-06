package org.example.authserver.config;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.UUID;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

/**
 * The OAuth2 / OIDC Authorization Server configuration.
 *
 * <p>There are two {@link SecurityFilterChain}s in this app (see also
 * {@link DefaultSecurityConfig}). Order matters:
 * <ol>
 *   <li><b>@Order(1)</b> (this class) only matches the OAuth2 protocol endpoints
 *       (/oauth2/authorize, /oauth2/token, /oauth2/jwks, /.well-known/...).</li>
 *   <li><b>@Order(2)</b> ({@link DefaultSecurityConfig}) matches everything else,
 *       e.g. the /login page, and configures form login.</li>
 * </ol>
 */
@Configuration
public class AuthorizationServerConfig {

    /**
     * Filter chain #1 — the OAuth2/OIDC protocol endpoints.
     */
    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
        // Applies the default security to the Authorization Server's protocol endpoints
        // and restricts THIS chain to only those endpoints (the "endpoints matcher").
        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer =
                OAuth2AuthorizationServerConfigurer.authorizationServer();

        http
            .securityMatcher(authorizationServerConfigurer.getEndpointsMatcher())
            .with(authorizationServerConfigurer, (authorizationServer) ->
                // Enable OpenID Connect 1.0 on top of plain OAuth2. OIDC adds the
                // /userinfo endpoint and the ID token, i.e. authentication info about
                // the user, not just authorization. Our client uses oauth2Login(),
                // which relies on OIDC.
                authorizationServer.oidc(Customizer.withDefaults())
            )
            .authorizeHttpRequests((authorize) ->
                authorize.anyRequest().authenticated()
            )
            // If an unauthenticated user hits /oauth2/authorize, send them to the login
            // page (served by the @Order(2) chain) instead of returning a 401.
            .exceptionHandling((exceptions) -> exceptions
                .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login"))
            );

        return http.build();
    }

    /**
     * The catalogue of client applications that are allowed to use this
     * authorization server. In production this would typically be backed by a
     * database; here we register a single in-memory client.
     */
    @Bean
    public RegisteredClientRepository registeredClientRepository() {
        RegisteredClient demoClient = RegisteredClient.withId(UUID.randomUUID().toString())
            // The client's public identifier and shared secret. The "{noop}" prefix
            // means the secret is stored in plain text (fine for a demo only!).
            .clientId("demo-client")
            .clientSecret("{noop}secret")
            // How the client proves its identity at the /token endpoint: HTTP Basic auth.
            .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
            // The grant types this client may use:
            //   AUTHORIZATION_CODE -> the interactive "redirect to login" browser flow.
            //   REFRESH_TOKEN      -> obtain new access tokens without re-logging-in.
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
            // After login, the auth server may only redirect back to this exact URI.
            // This must match the client app's configured redirect URI precisely.
            .redirectUri("http://localhost:8080/login/oauth2/code/demo-client")
            // Where the user may be sent after an OIDC logout.
            .postLogoutRedirectUri("http://localhost:8080/")
            // The scopes the client is permitted to request:
            //   openid  -> required for OIDC login (gives an ID token).
            //   profile -> basic profile claims.
            //   read    -> our custom scope; the resource server requires it.
            .scope(OidcScopes.OPENID)
            .scope(OidcScopes.PROFILE)
            .scope("read")
            // Force the consent screen so you can SEE the user approving scopes.
            .clientSettings(ClientSettings.builder().requireAuthorizationConsent(true).build())
            .build();

        return new InMemoryRegisteredClientRepository(demoClient);
    }

    /**
     * The key material used to SIGN JWT access/ID tokens.
     *
     * <p>We generate a fresh RSA key pair on every startup. The PRIVATE key signs
     * tokens; the PUBLIC key is published at /oauth2/jwks so resource servers (and
     * clients) can verify signatures without ever seeing the private key. Because the
     * key is regenerated each run, tokens do not survive a restart — perfectly fine
     * for learning, but in production you would load a stable, persisted key.
     */
    @Bean
    public JWKSource<SecurityContext> jwkSource() {
        KeyPair keyPair = generateRsaKey();
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
        RSAKey rsaKey = new RSAKey.Builder(publicKey)
            .privateKey(privateKey)
            .keyID(UUID.randomUUID().toString())
            .build();
        JWKSet jwkSet = new JWKSet(rsaKey);
        return new ImmutableJWKSet<>(jwkSet);
    }

    private static KeyPair generateRsaKey() {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(2048);
            return keyPairGenerator.generateKeyPair();
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to generate RSA key pair", ex);
        }
    }

    /**
     * A {@link JwtDecoder} so the authorization server can also validate the JWTs it
     * issued (needed, for example, by the OIDC /userinfo endpoint).
     */
    @Bean
    public JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource) {
        return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
    }

    /**
     * Top-level settings for the authorization server. With the defaults, the
     * "issuer" (the identity that appears in the {@code iss} claim of every token)
     * is derived from the incoming request, i.e. http://localhost:9000. The resource
     * server and client must point at exactly this issuer URL.
     */
    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        return AuthorizationServerSettings.builder().build();
    }
}
