package com.voterreview.sir.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@Entity
@Table(name = "sir_revision_log")
public class SirRevisionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private @Nullable Integer logId;

    @ManyToOne
    @JoinColumn(name = "voter_id")
    private @Nullable VoterRecord voterRecord;

    @Column(name = "revision_cycle_year", nullable = false)
    private int revisionCycleYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "change_type", length = 20)
    private @Nullable ChangeType changeType;

    @Column(name = "field_changed", length = 50)
    private @Nullable String fieldChanged;

    @Column(name = "old_value", columnDefinition = "TEXT")
    private @Nullable String oldValue;

    @Column(name = "new_value", columnDefinition = "TEXT")
    private @Nullable String newValue;

    @Column(name = "changed_at")
    private @NonNull LocalDateTime changedAt = LocalDateTime.now();

    protected SirRevisionLog() {
    }
}
