package com.voterreview.sir.dto;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public record VoterFieldDifference(
        @NonNull String field,
        @Nullable String oldValue,
        @Nullable String newValue) {
}
