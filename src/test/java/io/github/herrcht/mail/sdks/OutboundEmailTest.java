package io.github.herrcht.mail.sdks;

import io.github.herrcht.mail.sdks.mail.MailDeliveryException;
import io.github.herrcht.mail.sdks.mail.MailProviderConfig;
import io.github.herrcht.mail.sdks.mail.OutboundEmail;
import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OutboundEmailTest {

    @Test
    void buildsValidEmailWithHtmlAndText() {
        OutboundEmail email = OutboundEmail.builder()
                .to("player@example.com")
                .subject("Verify your account")
                .textBody("Code: 123456")
                .htmlBody("<p>Code: <b>123456</b></p>")
                .category("account-verification")
                .idempotencyKey("verify:usr-1:tok-1")
                .locale(Locale.forLanguageTag("pt-BR"))
                .putMetadata("userId", "usr-1")
                .build();

        assertEquals("player@example.com", email.to());
        assertEquals("Verify your account", email.subject());
        assertEquals("Code: 123456", email.textBody().orElseThrow());
        assertEquals("<p>Code: <b>123456</b></p>", email.htmlBody().orElseThrow());
        assertEquals("account-verification", email.category().orElseThrow());
        assertEquals("verify:usr-1:tok-1", email.idempotencyKey().orElseThrow());
        assertEquals("pt-BR", email.locale().toLanguageTag());
        assertEquals("usr-1", email.metadata().get("userId"));
    }

    @Test
    void rejectsEmailWithoutAnyBody() {
        assertThrows(IllegalArgumentException.class, () ->
                OutboundEmail.builder()
                        .to("player@example.com")
                        .subject("Empty body")
                        .build()
        );
    }

    @Test
    void parsesConfigSafely() throws MailDeliveryException {
        MailProviderConfig config = new MailProviderConfig(
                "noreply@herrcht.example.com",
                "Herrcht",
                "support@herrcht.example.com",
                Map.of("port", "587", "tls", "true")
        );

        assertEquals("noreply@herrcht.example.com", config.fromAddress().orElseThrow());
        assertEquals(587, config.getInt("port", 25));
        assertTrue(config.getBoolean("tls", false));
        assertThrows(MailDeliveryException.class, () -> config.requireString("apiKey"));
    }
}