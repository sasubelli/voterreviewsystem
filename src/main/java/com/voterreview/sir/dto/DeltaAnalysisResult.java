package com.voterreview.sir.dto;

public record DeltaAnalysisResult(
        int revisionLogEntries,
        int additions,
        int deletions,
        int modifications) {
}
