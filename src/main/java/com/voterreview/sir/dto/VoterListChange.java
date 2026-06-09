package com.voterreview.sir.dto;

import java.util.List;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public record VoterListChange(
        @NonNull String voterId,
        @Nullable String epicNumber,
        @Nullable String fullName,
        @NonNull String changeType,
        @NonNull String reason,
        @NonNull List<@NonNull VoterFieldDifference> differences) {
}
