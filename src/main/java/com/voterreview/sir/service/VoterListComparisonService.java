package com.voterreview.sir.service;

import com.voterreview.sir.dto.VoterFieldDifference;
import com.voterreview.sir.dto.VoterListChange;
import com.voterreview.sir.dto.VoterListComparisonResult;
import com.voterreview.sir.dto.VoterListComparisonSummary;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

@Service
public class VoterListComparisonService {

    public @NonNull VoterListComparisonResult compare(
            @NonNull InputStream oldListStream,
            @NonNull InputStream newListStream) throws IOException {
        Map<String, ComparableVoterRecord> oldRecords = readRecords(oldListStream);
        Map<String, ComparableVoterRecord> newRecords = readRecords(newListStream);
        List<VoterListChange> changes = new ArrayList<>();
        int unchanged = 0;

        TreeSet<String> voterIds = new TreeSet<>();
        voterIds.addAll(oldRecords.keySet());
        voterIds.addAll(newRecords.keySet());

        for (String voterId : voterIds) {
            ComparableVoterRecord oldRecord = oldRecords.get(voterId);
            ComparableVoterRecord newRecord = newRecords.get(voterId);
            if (oldRecord == null && newRecord != null) {
                changes.add(addition(newRecord));
            } else if (oldRecord != null && newRecord == null) {
                changes.add(deletion(oldRecord));
            } else if (oldRecord != null) {
                List<VoterFieldDifference> differences = differences(oldRecord, newRecord);
                if (differences.isEmpty()) {
                    unchanged++;
                } else {
                    changes.add(modification(newRecord, differences));
                }
            }
        }

        int additions = count(changes, "ADDITION");
        int deletions = count(changes, "DELETION");
        int modifications = count(changes, "MODIFICATION");
        VoterListComparisonSummary summary = new VoterListComparisonSummary(
                oldRecords.size(),
                newRecords.size(),
                additions,
                deletions,
                modifications,
                unchanged);
        return new VoterListComparisonResult(summary, changes.stream()
                .sorted(Comparator.comparing(VoterListChange::changeType).thenComparing(VoterListChange::voterId))
                .toList());
    }

    private @NonNull Map<@NonNull String, @NonNull ComparableVoterRecord> readRecords(
            @NonNull InputStream stream) throws IOException {
        Map<String, ComparableVoterRecord> records = new LinkedHashMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
                var parser = CSVFormat.DEFAULT.builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .setTrim(true)
                        .get()
                        .parse(reader)) {
            for (CSVRecord csv : parser) {
                ComparableVoterRecord record = new ComparableVoterRecord(
                        required(csv, "voter_id"),
                        optional(csv, "epic_number"),
                        optional(csv, "full_name"),
                        optional(csv, "relative_name"),
                        optional(csv, "age"),
                        optional(csv, "gender"),
                        optional(csv, "ac_code"),
                        optional(csv, "booth_number"),
                        optional(csv, "status"));
                records.put(record.voterId(), record);
            }
        }
        return records;
    }

    private @NonNull VoterListChange addition(@NonNull ComparableVoterRecord record) {
        return new VoterListChange(
                record.voterId(),
                record.epicNumber(),
                record.fullName(),
                "ADDITION",
                "Appears in the new list but not in the old list; add only after source enumeration evidence is confirmed.",
                List.of(new VoterFieldDifference("record", null, record.summary())));
    }

    private @NonNull VoterListChange deletion(@NonNull ComparableVoterRecord record) {
        return new VoterListChange(
                record.voterId(),
                record.epicNumber(),
                record.fullName(),
                "DELETION",
                "Appears in the old list but not in the new list; delete only after migration, death, duplicate, or eligibility evidence is verified.",
                List.of(new VoterFieldDifference("record", record.summary(), null)));
    }

    private @NonNull VoterListChange modification(
            @Nullable ComparableVoterRecord record,
            @NonNull List<@NonNull VoterFieldDifference> differences) {
        String reason = "Present in both lists with changed " + changedFields(differences)
                + "; review source documents before approving the modification.";
        return new VoterListChange(
                record == null ? "" : record.voterId(),
                record == null ? null : record.epicNumber(),
                record == null ? null : record.fullName(),
                "MODIFICATION",
                reason,
                differences);
    }

    private @NonNull List<@NonNull VoterFieldDifference> differences(
            @NonNull ComparableVoterRecord oldRecord,
            @Nullable ComparableVoterRecord newRecord) {
        if (newRecord == null) {
            return List.of();
        }
        List<VoterFieldDifference> differences = new ArrayList<>();
        addDifference(differences, "epic_number", oldRecord.epicNumber(), newRecord.epicNumber());
        addDifference(differences, "full_name", oldRecord.fullName(), newRecord.fullName());
        addDifference(differences, "relative_name", oldRecord.relativeName(), newRecord.relativeName());
        addDifference(differences, "age", oldRecord.age(), newRecord.age());
        addDifference(differences, "gender", oldRecord.gender(), newRecord.gender());
        addDifference(differences, "ac_code", oldRecord.acCode(), newRecord.acCode());
        addDifference(differences, "booth_number", oldRecord.boothNumber(), newRecord.boothNumber());
        addDifference(differences, "status", oldRecord.status(), newRecord.status());
        return differences;
    }

    private void addDifference(@NonNull List<@NonNull VoterFieldDifference> differences,
            @NonNull String field,
            @Nullable String oldValue,
            @Nullable String newValue) {
        if (!Objects.equals(normalize(oldValue), normalize(newValue))) {
            differences.add(new VoterFieldDifference(field, blankToNull(oldValue), blankToNull(newValue)));
        }
    }

    private int count(@NonNull List<@NonNull VoterListChange> changes, @NonNull String changeType) {
        return (int) changes.stream().filter(change -> changeType.equals(change.changeType())).count();
    }

    private @NonNull String changedFields(@NonNull List<@NonNull VoterFieldDifference> differences) {
        return String.join(", ", differences.stream().map(VoterFieldDifference::field).toList());
    }

    private @NonNull String required(@NonNull CSVRecord csv, @NonNull String header) {
        String value = optional(csv, header);
        if (value == null) {
            throw new IllegalArgumentException("Missing required CSV value: " + header);
        }
        return value;
    }

    private @Nullable String optional(@NonNull CSVRecord csv, @NonNull String header) {
        if (!csv.isMapped(header)) {
            return null;
        }
        return blankToNull(csv.get(header));
    }

    private @Nullable String blankToNull(@Nullable String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private @Nullable String normalize(@Nullable String value) {
        return value == null ? null : value.strip();
    }

    private record ComparableVoterRecord(
            @NonNull String voterId,
            @Nullable String epicNumber,
            @Nullable String fullName,
            @Nullable String relativeName,
            @Nullable String age,
            @Nullable String gender,
            @Nullable String acCode,
            @Nullable String boothNumber,
            @Nullable String status) {

        private @NonNull String summary() {
            return String.join(" | ", List.of(
                    valueOrBlank(epicNumber),
                    valueOrBlank(fullName),
                    valueOrBlank(acCode),
                    valueOrBlank(boothNumber)));
        }

        private static @NonNull String valueOrBlank(@Nullable String value) {
            return value == null ? "" : value;
        }
    }
}
