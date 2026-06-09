package com.voterreview.sir.dto;

public record DashboardSummary(
        int totalRecords,
        int confirmedDuplicates,
        int suspectedDeceased,
        int highRiskModifications) {
}
