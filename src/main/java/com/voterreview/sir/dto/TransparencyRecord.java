package com.voterreview.sir.dto;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public record TransparencyRecord(
        @NonNull String voterId,
        @NonNull String epicNumber,
        @NonNull String fullName,
        @Nullable String relativeName,
        @NonNull String acCode,
        int boothNumber,
        boolean confirmedDuplicates,
        boolean suspectedDeceased,
        boolean highRiskModifications) {
}
