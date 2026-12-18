package io.github.herrcht.mail.sdks.mail;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Representa uma mensagem transacional pronta para entrega pelo {@link MailProvider}.
 */
public final class OutboundEmail {

    private final String to;
    private final String replyTo;
    private final String subject;
    private final String textBody;
    private final String htmlBody;
    private final String category;
    private final String idempotencyKey;
    private final Locale locale;
    private final Map<String, String> metadata;

    private OutboundEmail(Builder builder) {
        this.to = requireNonBlank(builder.to, "to");
        this.replyTo = normalizeBlank(builder.replyTo);
        this.subject = requireNonBlank(builder.subject, "subject");
        this.textBody = normalizeBlank(builder.textBody);
        this.htmlBody = normalizeBlank(builder.htmlBody);
        if (this.textBody == null && this.htmlBody == null) {
            throw new IllegalArgumentException("At least one of textBody or htmlBody must be provided");
        }
        this.category = normalizeBlank(builder.category);
        this.idempotencyKey = normalizeBlank(builder.idempotencyKey);
        this.locale = builder.locale != null ? builder.locale : Locale.US;
        this.metadata = builder.metadata.isEmpty()
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(builder.metadata));
    }

    public static Builder builder() {
        return new Builder();
    }

    public String to() {
        return to;
    }

    public Optional<String> replyTo() {
        return Optional.ofNullable(replyTo);
    }

    public String subject() {
        return subject;
    }

    public Optional<String> textBody() {
        return Optional.ofNullable(textBody);
    }

    public Optional<String> htmlBody() {
        return Optional.ofNullable(htmlBody);
    }

    public Optional<String> category() {
        return Optional.ofNullable(category);
    }

    public Optional<String> idempotencyKey() {
        return Optional.ofNullable(idempotencyKey);
    }

    public Locale locale() {
        return locale;
    }

    public Map<String, String> metadata() {
        return metadata;
    }

    private static String requireNonBlank(String value, String field) {
        String normalized = normalizeBlank(value);
        if (normalized == null) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return normalized;
    }

    private static String normalizeBlank(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static final class Builder {
        private String to;
        private String replyTo;
        private String subject;
        private String textBody;
        private String htmlBody;
        private String category;
        private String idempotencyKey;
        private Locale locale;
        private final Map<String, String> metadata = new LinkedHashMap<>();

        private Builder() {}

        public Builder to(String to) {
            this.to = to;
            return this;
        }

        public Builder replyTo(String replyTo) {
            this.replyTo = replyTo;
            return this;
        }

        public Builder subject(String subject) {
            this.subject = subject;
            return this;
        }

        public Builder textBody(String textBody) {
            this.textBody = textBody;
            return this;
        }

        public Builder htmlBody(String htmlBody) {
            this.htmlBody = htmlBody;
            return this;
        }

        public Builder category(String category) {
            this.category = category;
            return this;
        }

        public Builder idempotencyKey(String idempotencyKey) {
            this.idempotencyKey = idempotencyKey;
            return this;
        }

        public Builder locale(Locale locale) {
            this.locale = locale;
            return this;
        }

        public Builder putMetadata(String key, String value) {
            Objects.requireNonNull(key, "metadata key must not be null");
            if (value != null) {
                this.metadata.put(key.trim(), value.trim());
            }
            return this;
        }

        public OutboundEmail build() {
            return new OutboundEmail(this);
        }
    }
}