# Herrcht Mail SDK (`herrcht-mail-sdk`)

Lightweight, zero-dependency Java 25 Service Provider Interface (SPI) for building custom email delivery plugins for **Herrcht Server**.

## Why an SDK?
Running a self-hosted MTA with clean IP reputation (SPF, DKIM, DMARC) is operationally heavy for community server operators. While `herrcht-server` ships with a built-in **SMTP Relay** adapter, this SDK lets administrators and developers integrate any HTTP transactional email API (such as Resend, Amazon SES, Postmark, Mailgun, or Brevo) as an external `.jar` plugin.

## Consuming the SDK via Maven Central

Add the dependency to your project's `pom.xml` (no custom repository or authentication required):

```xml
<dependencies>
    <dependency>
        <groupId>io.github.herrcht.sdks</groupId>
        <artifactId>herrcht-mail-sdk</artifactId>
        <version>0.1.1</version>
    </dependency>
</dependencies>

```

> **Legacy GitHub Packages note:** Earlier versions were published under `io.github.herrcht:herrcht-mail-sdk` on GitHub Packages (`https://maven.pkg.github.com/herrcht/herrcht-mail-sdk`), which required `read:packages` credentials. New releases target Maven Central under `io.github.herrcht.sdks`.

## Building a Custom Provider Plugin

1. Implement `MailProvider` with a public no-arg constructor:

```java
package com.example.herrcht.resend;

import io.github.herrcht.mail.sdks.mail.*;

public class ResendMailProvider implements MailProvider {
    private MailProviderConfig config;

    @Override
    public String providerId() {
        return "resend";
    }

    @Override
    public void initialize(MailProviderConfig config) throws MailDeliveryException {
        this.config = config;
        config.requireString("apiKey");
    }

    @Override
    public MailDeliveryResult send(OutboundEmail email) throws MailDeliveryException {
        // Call external HTTP API using config.requireString("apiKey") and config.fromAddress()
        // Throw MailDeliveryException.transientFailure(...) on HTTP 429 / 5xx / network timeout
        // Throw MailDeliveryException.permanent(...) on HTTP 401 / 403 / invalid recipient
        return MailDeliveryResult.accepted(providerId(), "msg_12345");
    }
}

```

2. Register your implementation in `src/main/resources/META-INF/services/io.github.herrcht.mail.sdks.mail.MailProvider`:

```text
com.example.herrcht.resend.ResendMailProvider

```

3. Drop your packaged `.jar` into the server's plugins directory (`HERRCHT_PLUGINS_DIR`) and set `HERRCHT_MAIL_PROVIDER=resend`.
