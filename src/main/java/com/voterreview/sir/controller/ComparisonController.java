package com.voterreview.sir.controller;

import com.voterreview.sir.dto.VoterListComparisonResult;
import com.voterreview.sir.service.VoterListComparisonService;
import java.io.IOException;
import org.jspecify.annotations.NonNull;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ComparisonController {

    private final VoterListComparisonService comparisonService;

    public ComparisonController(VoterListComparisonService comparisonService) {
        this.comparisonService = comparisonService;
    }

    @PostMapping(path = "/api/internal/revisions/compare", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public @NonNull VoterListComparisonResult compare(
            @RequestParam("oldList") MultipartFile oldList,
            @RequestParam("newList") MultipartFile newList) throws IOException {
        return comparisonService.compare(oldList.getInputStream(), newList.getInputStream());
    }
}
