package com.voterreview.sir.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@Entity
@Table(name = "voter_records")
public class VoterRecord {

    @Id
    @Column(name = "voter_id", length = 20, nullable = false)
    private @NonNull String voterId = "";

    @Column(name = "epic_number", length = 20, nullable = false, unique = true)
    private @NonNull String epicNumber = "";

    @Column(name = "full_name", length = 150, nullable = false)
    private @NonNull String fullName = "";

    @Column(name = "relative_name", length = 150)
    private @Nullable String relativeName;

    @Column(name = "age", nullable = false)
    private int age;

    @Column(name = "gender", length = 10)
    private @Nullable String gender;

    @Column(name = "ac_code", length = 10, nullable = false)
    private @NonNull String acCode = "";

    @Column(name = "booth_number", nullable = false)
    private int boothNumber;

    @Column(name = "aadhaar_secure_token", length = 64, unique = true)
    private @Nullable String aadhaarSecureToken;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private @NonNull VoterStatus status = VoterStatus.ACTIVE;

    protected VoterRecord() {
    }

    public VoterRecord(@NonNull String voterId, @NonNull String epicNumber, @NonNull String fullName,
            @Nullable String relativeName, int age, @Nullable String gender, @NonNull String acCode,
            int boothNumber, @Nullable String aadhaarSecureToken, @NonNull VoterStatus status) {
        this.voterId = voterId;
        this.epicNumber = epicNumber;
        this.fullName = fullName;
        this.relativeName = relativeName;
        this.age = age;
        this.gender = gender;
        this.acCode = acCode;
        this.boothNumber = boothNumber;
        this.aadhaarSecureToken = aadhaarSecureToken;
        this.status = status;
    }

    public @NonNull String getVoterId() {
        return voterId;
    }

    public @NonNull String getEpicNumber() {
        return epicNumber;
    }

    public @NonNull String getFullName() {
        return fullName;
    }

    public @Nullable String getRelativeName() {
        return relativeName;
    }

    public int getAge() {
        return age;
    }

    public @Nullable String getGender() {
        return gender;
    }

    public @NonNull String getAcCode() {
        return acCode;
    }

    public int getBoothNumber() {
        return boothNumber;
    }

    public @Nullable String getAadhaarSecureToken() {
        return aadhaarSecureToken;
    }

    public @NonNull VoterStatus getStatus() {
        return status;
    }
}
