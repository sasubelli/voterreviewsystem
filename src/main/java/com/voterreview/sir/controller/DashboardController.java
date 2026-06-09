package com.voterreview.sir.controller;

import com.voterreview.sir.dto.DashboardPayload;
import com.voterreview.sir.dto.DashboardSummary;
import com.voterreview.sir.dto.TransparencyRecord;
import com.voterreview.sir.repository.VoterRecordRepository;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardController {

    private final VoterRecordRepository voterRecordRepository;

    public DashboardController(VoterRecordRepository voterRecordRepository) {
        this.voterRecordRepository = voterRecordRepository;
    }

    @GetMapping("/api/public/dashboard")
    public @NonNull DashboardPayload dashboard(
            @RequestParam("acCode") @NonNull String acCode,
            @RequestParam("boothNumber") int boothNumber) {
        List<TransparencyRecord> records = voterRecordRepository.findTransparencyPayload(acCode, boothNumber);
        DashboardSummary summary = new DashboardSummary(
                records.size(),
                count(records, TransparencyRecord::confirmedDuplicates),
                count(records, TransparencyRecord::suspectedDeceased),
                count(records, TransparencyRecord::highRiskModifications));
        return new DashboardPayload(summary, records);
    }

    private int count(@NonNull List<@NonNull TransparencyRecord> records, Flag flag) {
        return (int) records.stream().filter(flag::enabled).count();
    }

    @FunctionalInterface
    private interface Flag {
        boolean enabled(@NonNull TransparencyRecord record);
    }
}
