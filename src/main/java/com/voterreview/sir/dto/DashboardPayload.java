package com.voterreview.sir.dto;

import java.util.List;
import org.jspecify.annotations.NonNull;

public record DashboardPayload(
        @NonNull DashboardSummary summary,
        @NonNull List<@NonNull TransparencyRecord> records) {
}
