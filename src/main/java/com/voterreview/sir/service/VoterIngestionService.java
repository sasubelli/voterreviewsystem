package com.voterreview.sir.service;

import com.voterreview.sir.dto.DeltaAnalysisResult;
import com.voterreview.sir.dto.IngestionResult;
import com.voterreview.sir.service.DeltaAnalysisEngine.StageVoterRecord;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

@Service
public class VoterIngestionService {

    private final AadhaarVaultService vaultService;
    private final DeltaAnalysisEngine deltaAnalysisEngine;

    public VoterIngestionService(AadhaarVaultService vaultService, DeltaAnalysisEngine deltaAnalysisEngine) {
        this.vaultService = vaultService;
        this.deltaAnalysisEngine = deltaAnalysisEngine;
    }

    public @NonNull IngestionResult ingest(@NonNull InputStream stream, int revisionCycleYear) throws IOException {
        List<StageVoterRecord> records = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
                CSVParser parser = CSVFormat.DEFAULT.builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .setTrim(true)
                        .get()
                        .parse(reader)) {
            parser.stream().forEach(csv -> records.add(new StageVoterRecord(
                    csv.get("voter_id"),
                    csv.get("epic_number"),
                    csv.get("full_name"),
                    blankToNull(csv.get("relative_name")),
                    Integer.parseInt(csv.get("age")),
                    blankToNull(csv.get("gender")),
                    csv.get("ac_code"),
                    Integer.parseInt(csv.get("booth_number")),
                    secureToken(csv.get("identity_material")),
                    defaultStatus(blankToNull(csv.get("status"))))));
        }
        DeltaAnalysisResult delta = deltaAnalysisEngine.analyze(records, revisionCycleYear);
        return new IngestionResult(
                records.size(),
                delta.revisionLogEntries(),
                delta.additions(),
                delta.deletions(),
                delta.modifications(),
                records.stream().map(StageVoterRecord::acCode).distinct().sorted().toList(),
                records.stream().map(StageVoterRecord::boothNumber).distinct().sorted().toList());
    }

    private @Nullable String secureToken(@Nullable String identityMaterial) {
        if (identityMaterial == null || identityMaterial.isBlank()) {
            return null;
        }
        return vaultService.secureToken(identityMaterial);
    }

    private @Nullable String blankToNull(@Nullable String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private @NonNull String defaultStatus(@Nullable String value) {
        return value == null ? "ACTIVE" : value;
    }
}
