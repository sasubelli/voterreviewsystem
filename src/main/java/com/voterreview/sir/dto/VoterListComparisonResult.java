package com.voterreview.sir.dto;

import java.util.List;
import org.jspecify.annotations.NonNull;

public record VoterListComparisonResult(
        @NonNull VoterListComparisonSummary summary,
        @NonNull List<@NonNull VoterListChange> changes) {
}
