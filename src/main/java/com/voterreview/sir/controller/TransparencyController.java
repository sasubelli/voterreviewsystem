package com.voterreview.sir.controller;

import com.voterreview.sir.dto.DuplicateCandidate;
import com.voterreview.sir.dto.TransparencyRecord;
import com.voterreview.sir.repository.VoterRecordRepository;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TransparencyController {

    private final VoterRecordRepository voterRecordRepository;

    public TransparencyController(VoterRecordRepository voterRecordRepository) {
        this.voterRecordRepository = voterRecordRepository;
    }

    @GetMapping("/api/public/assembly/{acCode}/booths/{boothNumber}/transparency")
    public @NonNull List<@NonNull TransparencyRecord> boothTransparency(
            @PathVariable @NonNull String acCode,
            @PathVariable int boothNumber) {
        return voterRecordRepository.findTransparencyPayload(acCode, boothNumber);
    }

    @GetMapping("/api/public/duplicates")
    public @NonNull List<@NonNull DuplicateCandidate> duplicates(@RequestParam("name") @NonNull String name) {
        return voterRecordRepository.findNameMatches(name);
    }
}
