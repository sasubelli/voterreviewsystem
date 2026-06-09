package com.voterreview.sir.controller;

import com.voterreview.sir.dto.IngestionResult;
import com.voterreview.sir.service.VoterIngestionService;
import java.io.IOException;
import org.jspecify.annotations.NonNull;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class IngestionController {

    private final VoterIngestionService ingestionService;

    public IngestionController(VoterIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping(path = "/api/internal/revisions/ingest", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public @NonNull IngestionResult ingest(
            @RequestParam("revisionCycleYear") int revisionCycleYear,
            @RequestParam("file") MultipartFile file) throws IOException {
        return ingestionService.ingest(file.getInputStream(), revisionCycleYear);
    }
}
