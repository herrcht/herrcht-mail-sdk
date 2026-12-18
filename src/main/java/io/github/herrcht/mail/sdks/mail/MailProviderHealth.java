package io.github.herrcht.mail.sdks.mail;

import java.time.Instant;
import java.util.Objects;

/**
 * Estado de saúde retornado por {@link MailProvider#healthCheck()}.
 */
public record MailProviderHealth(
        String providerId,
        boolean healthy,
        String details,
        Instant checkedAt
) {
    public MailProviderHealth {
        Objects.requireNonNull(providerId, "providerId must not be null");
        checkedAt = checkedAt != null ? checkedAt : Instant.now();
    }

    public static MailProviderHealth healthy(String providerId, String details) {
        return new MailProviderHealth(providerId, true, details, Instant.now());
    }

    public static MailProviderHealth unhealthy(String providerId, String details) {
        return new MailProviderHealth(providerId, false, details, Instant.now());
    }
}