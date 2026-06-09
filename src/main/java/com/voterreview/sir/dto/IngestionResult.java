package com.voterreview.sir.dto;

import java.util.List;
import org.jspecify.annotations.NonNull;

public record IngestionResult(
        int processedRecords,
        int revisionLogEntries,
        int additions,
        int deletions,
        int modifications,
        @NonNull List<@NonNull String> acCodes,
        @NonNull List<Integer> boothNumbers) {
}
