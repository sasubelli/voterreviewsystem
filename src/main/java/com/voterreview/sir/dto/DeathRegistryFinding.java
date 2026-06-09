package com.voterreview.sir.dto;

import org.jspecify.annotations.NonNull;

public record DeathRegistryFinding(
        @NonNull String voterId,
        @NonNull String registryEndpoint,
        boolean suspectedDeceased) {
}
