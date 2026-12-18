package io.github.herrcht.mail.sdks.mail;

/**
 * Exceção lançada por implementações de {@link MailProvider}.
 *
 * <p>A flag {@link #isTransient()} orienta o Outbox do Herrcht Server sobre se a entrega
 * deve ser agendada para nova tentativa (ex.: timeout, rate limit HTTP 429, SMTP 4xx) ou
 * marcada como falha definitiva imediatamente (ex.: credenciais inválidas, domínio rejeitado).</p>
 */
public class MailDeliveryException extends Exception {

    private final boolean transientError;
    private final String providerErrorCode;

    public MailDeliveryException(String message, boolean transientError) {
        this(message, transientError, null, null);
    }

    public MailDeliveryException(String message, boolean transientError, Throwable cause) {
        this(message, transientError, null, cause);
    }

    public MailDeliveryException(
            String message,
            boolean transientError,
            String providerErrorCode,
            Throwable cause
    ) {
        super(message, cause);
        this.transientError = transientError;
        this.providerErrorCode = providerErrorCode;
    }

    public static MailDeliveryException transientFailure(String message) {
        return new MailDeliveryException(message, true);
    }

    public static MailDeliveryException transientFailure(String message, Throwable cause) {
        return new MailDeliveryException(message, true, cause);
    }

    public static MailDeliveryException permanent(String message) {
        return new MailDeliveryException(message, false);
    }

    public static MailDeliveryException permanent(String message, Throwable cause) {
        return new MailDeliveryException(message, false, cause);
    }

    public boolean isTransient() {
        return transientError;
    }

    public String getProviderErrorCode() {
        return providerErrorCode;
    }
}