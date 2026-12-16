# Herrcht Mail SDK (`herrcht-mail-sdk`)

Lightweight, zero-dependency Java 21 Service Provider Interface (SPI) for building custom email delivery plugins for **Herrcht Server**.

## Why an SDK?
Running a self-hosted MTA with clean IP reputation (SPF, DKIM, DMARC) is operationally heavy for community server operators. While `herrcht-server` ships with a built-in **SMTP Relay** adapter, this SDK lets administrators and developers integrate any HTTP transactional email API (such as Resend, Amazon SES, Postmark, Mailgun, or Brevo) as an external `.jar` plugin.

## Consuming the SDK via GitHub Packages

Add the GitHub Packages repository and dependency to your project's `pom.xml`:

```xml
<repositories>
    <repository>
        <id>github</id>
        <url>[https://maven.pkg.github.com/herrcht/herrcht-mail-sdk](https://maven.pkg.github.com/herrcht/herrcht-mail-sdk)</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>io.github.herrcht</groupId>
        <artifactId>herrcht-mail-sdk</artifactId>
        <version>0.1.0</version>
    </dependency>
</dependencies>

```

*(Note: GitHub Packages requires authenticating with a GitHub Personal Access Token with `read:packages` scope in your `~/.m2/settings.xml`, or using `GITHUB_TOKEN` inside GitHub Actions.)*

## Building a Custom Provider Plugin

1. Implement `io.github.herrcht.mail.sdk.MailProvider` with a public no-arg constructor:

```java
package com.example.herrcht.resend;

import io.github.herrcht.mail.sdk.*;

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

2. Register your implementation in `src/main/resources/META-INF/services/io.github.herrcht.mail.sdk.MailProvider`:

```text
com.example.herrcht.resend.ResendMailProvider

```

3. Drop your packaged `.jar` into the server's plugins directory (`HERRCHT_PLUGINS_DIR`) and set `HERRCHT_MAIL_PROVIDER=resend`.