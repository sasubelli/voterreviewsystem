package com.voterreview.sir.config;

import java.util.List;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sir")
public record SirProperties(
        @NonNull Identity identity,
        @NonNull DeathRegistry deathRegistry) {

    public record Identity(@NonNull String salt) {
    }

    public record DeathRegistry(@NonNull List<@NonNull String> endpoints) {
    }
}
