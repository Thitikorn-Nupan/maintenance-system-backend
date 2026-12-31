package com.ttknp.maintenancesystembackendmodify.services.social;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SocialLoginServiceTest {

    private final Map<String, Object> claims = new HashMap<>();
    private HttpServer server;
    private String received;
    private int status = 200;
    private String tokenUrl;
    private SocialLoginService service;

    @BeforeEach
    void aServerInsteadOfGoogle() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        ObjectMapper mapper = new ObjectMapper();
        server.createContext("/", exchange -> {
            received = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(mapper.writeValueAsBytes(claims));
            byte[] answer = mapper.writeValueAsBytes(Map.of("id_token", "header." + payload + ".signature"));
            exchange.sendResponseHeaders(status, answer.length);
            exchange.getResponseBody().write(answer);
            exchange.close();
        });
        server.start();
        tokenUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/token";
        service = new SocialLoginService("", "", "client", "se&cret", "https://line", tokenUrl, "https://google", tokenUrl, "http://localhost:4200/line", "", true, "http://localhost:4200/", mapper);
        claims.putAll(Map.of("iss", "https://accounts.google.com", "aud", "client", "sub", "123", "nonce", "n", "name", "Somsri",
                "exp", Instant.now().getEpochSecond() + 60, "email", "somsri@gmail.com", "email_verified", true));
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    @Test
    void startsWithTheAddressOfTheProvider() {
        SocialLoginService.Start start = service.start("google");
        assertTrue(start.url().startsWith("https://google?"));
        assertTrue(start.url().contains("redirect_uri=http%3A%2F%2Flocalhost%3A4200%2Fauth%2Fgoogle%2Fcallback"));
        assertTrue(start.url().contains("scope=openid%20email%20profile"));
        assertTrue(start.url().contains("state=" + start.state()));
        assertFalse(start.url().contains(start.codeVerifier()) || start.url().contains("cret"));
        assertThrows(ContentNotAllowed.class, () -> service.start("line")); // has no id and secret
        assertThrows(ContentNotAllowed.class, () -> service.start("facebook"));
    }

    @Test
    void tellsWhoSomebodyIs() {
        assertEquals(new SocialIdentity("google", "123", "Somsri", "somsri@gmail.com", null, null), service.identify("google", "c", "n", "v"));
        assertTrue(received.contains("client_secret=se%26cret") && received.contains("code_verifier=v"));
    }

    @Test
    void onlyTrustsAMailboxOfGoogle() {
        claims.put("email", "somsri@example.com");
        assertNull(service.identify("google", "c", "n", "v").email());
        assertEquals("somsri@example.com", service.identify("google", "c", "n", "v").suggestedEmail());
        claims.put("hd", "example.com");
        assertEquals("somsri@example.com", service.identify("google", "c", "n", "v").email());
        claims.put("email_verified", false);
        assertNull(service.identify("google", "c", "n", "v").email());
    }

    @Test
    void anEmailFromLineCounts() {
        service = new SocialLoginService("client", "secret", "", "", "https://line", tokenUrl, "", "", "", "", true, "http://localhost:4200", new ObjectMapper());
        assertTrue(service.start("line").url().contains("scope=openid%20profile%20email"));
        assertTrue(service.start("line").url().contains("redirect_uri=http%3A%2F%2Flocalhost%3A4200%2Fauth%2Fline%2Fcallback"));
        claims.put("iss", "https://access.line.me");
        claims.put("email", "somsri@example.com");
        claims.remove("email_verified");
        assertEquals("somsri@example.com", service.identify("line", "c", "n", "v").email());
        claims.remove("email");
        assertNull(service.identify("line", "c", "n", "v").email());
        assertNull(service.identify("line", "c", "n", "v").suggestedEmail());
    }

    @Test
    void refusesATokenForSomethingElse() {
        for (Map.Entry<String, Object> wrong : Map.<String, Object>of("iss", "https://evil.example", "aud", "another", "nonce", "x", "exp", 1, "sub", "").entrySet()) {
            Object right = claims.put(wrong.getKey(), wrong.getValue());
            assertThrows(ContentNotAllowed.class, () -> service.identify("google", "c", "n", "v"), wrong.getKey());
            claims.put(wrong.getKey(), right);
        }
        status = 400;
        assertThrows(ContentNotAllowed.class, () -> service.identify("google", "c", "n", "v"));
    }

}
