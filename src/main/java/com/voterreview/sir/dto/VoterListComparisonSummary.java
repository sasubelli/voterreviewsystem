package com.voterreview.sir.dto;

public record VoterListComparisonSummary(
        int oldRecords,
        int newRecords,
        int additions,
        int deletions,
        int modifications,
        int unchanged) {
}
