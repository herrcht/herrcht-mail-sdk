package io.github.herrcht.mail.sdks.mail;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Confirmação retornada pelo {@link MailProvider} após aceitar a mensagem para entrega.
 */
public record MailDeliveryResult(
        String providerId,
        String providerMessageId,
        Instant acceptedAt
) {
    public MailDeliveryResult {
        Objects.requireNonNull(providerId, "providerId must not be null");
        acceptedAt = acceptedAt != null ? acceptedAt : Instant.now();
    }

    public static MailDeliveryResult accepted(String providerId, String providerMessageId) {
        return new MailDeliveryResult(providerId, providerMessageId, Instant.now());
    }

    public Optional<String> optionalMessageId() {
        return Optional.ofNullable(providerMessageId).filter(s -> !s.isBlank());
    }
}