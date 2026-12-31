package com.ttknp.maintenancesystembackendmodify.services.social;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.links.SecretToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Asks LINE and Google who somebody is, with the authorization code flow of OpenID Connect.
 * Each needs an id and a secret: line_channel_id, line_channel_secret, google_client_id, google_client_secret. Keep the
 * secrets in ENC(...). Without them that button says that it is not set up. At LINE and Google, register the callback URL:
 * app_url + /auth/line/callback and app_url + /auth/google/callback, or line_redirect_uri and google_redirect_uri.
 * LINE only gives emails to a channel that applied for it. Set line_email_scope to true once their console shows
 * "Applied" at Email address permission. Whoever comes without an email enters one, and confirms it with a code.
 */
@Service
public class SocialLoginService {

    private static final Logger log = LoggerFactory.getLogger(SocialLoginService.class);

    /** What the browser needs. It keeps everything but the url until it is back, and sends it along with the code */
    public record Start(String url, String state, String nonce, String codeVerifier) {
    }

    private final Map<String, SocialProvider> providers;
    private final ObjectMapper objectMapper;
    // Not one of Spring, because those write what they send to the debug log, and that includes the secrets
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public SocialLoginService(@Value("${line_channel_id:}") String lineId,
                              @Value("${line_channel_secret:}") String lineSecret,
                              @Value("${google_client_id:}") String googleId,
                              @Value("${google_client_secret:}") String googleSecret,
                              @Value("${line_url:https://access.line.me/oauth2/v2.1/authorize}") String lineUrl,
                              @Value("${line_token_url:https://api.line.me/oauth2/v2.1/token}") String lineTokenUrl,
                              @Value("${google_url:https://accounts.google.com/o/oauth2/v2/auth}") String googleUrl,
                              @Value("${google_token_url:https://oauth2.googleapis.com/token}") String googleTokenUrl,
                              @Value("${line_redirect_uri:}") String lineRedirectUri,
                              @Value("${google_redirect_uri:}") String googleRedirectUri,
                              @Value("${line_email_scope:false}") boolean lineEmailScope,
                              @Value("${app_url:http://localhost:4200}") String appUrl,
                              ObjectMapper objectMapper) {
        String callback = appUrl.replaceAll("/+$", "") + "/auth/%s/callback";
        providers = Map.of(
                "line", new SocialProvider("line", "LINE", lineUrl, lineTokenUrl,
                        List.of("https://access.line.me"), lineEmailScope ? "openid profile email" : "openid profile",
                        lineRedirectUri.isBlank() ? callback.formatted("line") : lineRedirectUri.trim(), lineId.trim(), lineSecret.trim()),
                "google", new SocialProvider("google", "Google", googleUrl, googleTokenUrl,
                        List.of("https://accounts.google.com", "accounts.google.com"), "openid email profile",
                        googleRedirectUri.isBlank() ? callback.formatted("google") : googleRedirectUri.trim(), googleId.trim(), googleSecret.trim()));
        this.objectMapper = objectMapper;
    }

    public Start start(String providerName) {
        SocialProvider provider = find(providerName);
        Start start = new Start(null, SecretToken.create(), SecretToken.create(), SecretToken.create());
        String url = provider.authorizeUrl() + "?" + form(Map.of(
                "response_type", "code",
                "client_id", provider.clientId(),
                "redirect_uri", provider.redirectUri(),
                "scope", provider.scope(),
                "state", start.state(),
                "nonce", start.nonce(),
                "code_challenge", SecretToken.challenge(start.codeVerifier()),
                "code_challenge_method", "S256"));
        return new Start(url, start.state(), start.nonce(), start.codeVerifier());
    }

    /** Exchanges the code that the browser came back with. A code works once */
    public SocialIdentity identify(String providerName, String code, String nonce, String codeVerifier) {
        SocialProvider provider = find(providerName);
        if (code == null || nonce == null || codeVerifier == null) {
            throw refused(provider, null);
        }
        JsonNode claims;
        try {
            HttpResponse<String> response = httpClient.send(HttpRequest.newBuilder(URI.create(provider.tokenUrl()))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(form(Map.of(
                            "grant_type", "authorization_code",
                            "code", code,
                            "redirect_uri", provider.redirectUri(),
                            "client_id", provider.clientId(),
                            "client_secret", provider.clientSecret(),
                            "code_verifier", codeVerifier))))
                    .build(), HttpResponse.BodyHandlers.ofString());
            JsonNode answer = objectMapper.readTree(response.body());
            if (response.statusCode() != 200) {
                log.error("{} answered {} {} {}", provider, response.statusCode(), answer.path("error").asText(), answer.path("error_description").asText());
                throw refused(provider, null);
            }
            // It comes straight from the provider over https, so the signature has nothing to add
            claims = objectMapper.readTree(Base64.getUrlDecoder().decode(answer.path("id_token").asText().split("\\.")[1]));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw refused(provider, exception);
        } catch (ContentNotAllowed exception) {
            throw exception;
        } catch (Exception exception) {
            log.error("Could not log in with {}", provider, exception);
            throw refused(provider, exception);
        }
        String subject = claims.path("sub").asText();
        if (!provider.issuers().contains(claims.path("iss").asText())
                || !provider.clientId().equals(claims.path("aud").asText())
                || !nonce.equals(claims.path("nonce").asText())
                || claims.path("exp").asLong() < Instant.now().getEpochSecond() - 60
                || subject.isBlank()) {
            log.error("The id token of {} is not for this login", provider);
            throw refused(provider, null);
        }
        String email = claims.path("email").asText().trim();
        String picture = claims.path("picture").asText();
        boolean certain = isCertain(provider, email, claims);
        return new SocialIdentity(provider.name(), subject, claims.path("name").asText().trim(), certain ? email : null,
                certain || email.isEmpty() ? null : email, picture.startsWith("https://") ? picture : null);
    }

    /**
     * Google answers for the mailboxes that it has itself: gmail.com, and those of companies (hd). Any other address was
     * confirmed once, but may belong to somebody else by now.
     * An email from LINE counts as confirmed. Their documentation does not say so, which is why SocialLoginDTO still asks
     * for a code when it is the email of an admin
     */
    private static boolean isCertain(SocialProvider provider, String email, JsonNode claims) {
        if (provider.name().equals("line")) {
            return !email.isEmpty();
        }
        return claims.path("email_verified").asBoolean()
                && (email.toLowerCase(Locale.ROOT).endsWith("@gmail.com") || claims.hasNonNull("hd"));
    }

    private SocialProvider find(String name) {
        SocialProvider provider = name == null ? null : providers.get(name);
        if (provider == null) {
            throw new ContentNotAllowed(new RuntimeException("Choose LINE or Google"));
        }
        if (!provider.isSetUp()) {
            throw new ContentNotAllowed(new RuntimeException("Log in with " + provider.title() + " is not set up yet. Use your email and password"));
        }
        return provider;
    }

    private static ContentNotAllowed refused(SocialProvider provider, Exception cause) {
        return new ContentNotAllowed(new RuntimeException(provider.title() + " did not confirm who you are. Try again", cause));
    }

    private static String form(Map<String, String> values) {
        return values.entrySet().stream()
                .map(value -> value.getKey() + "=" + URLEncoder.encode(value.getValue(), StandardCharsets.UTF_8).replace("+", "%20"))
                .collect(Collectors.joining("&"));
    }

}
