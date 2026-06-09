package com.voterreview.sir.dto;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public interface DuplicateCandidate {

    @NonNull String getVoterId();

    @NonNull String getEpicNumber();

    @NonNull String getFullName();

    @Nullable String getRelativeName();

    @NonNull String getAcCode();

    Integer getBoothNumber();

    Double getSimilarityScore();
}
