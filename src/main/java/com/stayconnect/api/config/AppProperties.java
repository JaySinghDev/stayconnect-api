package com.stayconnect.api.config;

import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Settings under the {@code app} prefix. */
@ConfigurationProperties("app")
public record AppProperties(@DefaultValue Jwt jwt, @DefaultValue Cors cors) {

    /** @param secret signing key, at least 32 bytes; a temporary key is generated when blank */
    public record Jwt(@DefaultValue("") String secret, @DefaultValue("1h") Duration expiration) {
    }

    public record Cors(@DefaultValue List<String> allowedOrigins) {
    }
}
