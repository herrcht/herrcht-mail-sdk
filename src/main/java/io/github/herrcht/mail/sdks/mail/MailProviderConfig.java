package io.github.herrcht.mail.sdks.mail;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Encapsula os dados globais do remetente e as propriedades específicas do provedor.
 */
public final class MailProviderConfig {

    private final String fromAddress;
    private final String fromName;
    private final String replyTo;
    private final Map<String, String> properties;

    public MailProviderConfig(
            String fromAddress,
            String fromName,
            String replyTo,
            Map<String, String> properties
    ) {
        this.fromAddress = normalizeBlank(fromAddress);
        this.fromName = normalizeBlank(fromName);
        this.replyTo = normalizeBlank(replyTo);
        if (properties == null || properties.isEmpty()) {
            this.properties = Collections.emptyMap();
        } else {
            Map<String, String> copy = new LinkedHashMap<>();
            properties.forEach((k, v) -> {
                if (k != null && v != null) {
                    copy.put(k.trim(), v.trim());
                }
            });
            this.properties = Collections.unmodifiableMap(copy);
        }
    }

    public Optional<String> fromAddress() {
        return Optional.ofNullable(fromAddress);
    }

    public Optional<String> fromName() {
        return Optional.ofNullable(fromName);
    }

    public Optional<String> replyTo() {
        return Optional.ofNullable(replyTo);
    }

    public Map<String, String> properties() {
        return properties;
    }

    public Optional<String> getString(String key) {
        Objects.requireNonNull(key, "key must not be null");
        return Optional.ofNullable(normalizeBlank(properties.get(key)));
    }

    public String requireString(String key) throws MailDeliveryException {
        return getString(key).orElseThrow(() ->
                MailDeliveryException.permanent("Missing required mail provider property: " + key)
        );
    }

    public int getInt(String key, int defaultValue) throws MailDeliveryException {
        Optional<String> raw = getString(key);
        if (raw.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(raw.get());
        } catch (NumberFormatException ex) {
            throw MailDeliveryException.permanent("Invalid integer for property '" + key + "': " + raw.get(), ex);
        }
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return getString(key)
                .map(val -> "true".equalsIgnoreCase(val) || "1".equals(val) || "yes".equalsIgnoreCase(val))
                .orElse(defaultValue);
    }

    private static String normalizeBlank(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}