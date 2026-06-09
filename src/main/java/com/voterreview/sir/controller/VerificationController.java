package com.voterreview.sir.controller;

import com.voterreview.sir.domain.VoterRecord;
import com.voterreview.sir.dto.DeathRegistryFinding;
import com.voterreview.sir.repository.VoterRecordRepository;
import com.voterreview.sir.service.DeathRegistryVerificationEngine;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class VerificationController {

    private final VoterRecordRepository voterRecordRepository;
    private final DeathRegistryVerificationEngine verificationEngine;

    public VerificationController(VoterRecordRepository voterRecordRepository,
            DeathRegistryVerificationEngine verificationEngine) {
        this.voterRecordRepository = voterRecordRepository;
        this.verificationEngine = verificationEngine;
    }

    @GetMapping("/api/internal/voters/{voterId}/death-registry-check")
    @ResponseStatus(HttpStatus.OK)
    public @NonNull List<@NonNull DeathRegistryFinding> deathRegistryCheck(
            @PathVariable @NonNull String voterId) {
        VoterRecord record = voterRecordRepository.findById(voterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Voter record not found"));
        return verificationEngine.verify(record);
    }
}
