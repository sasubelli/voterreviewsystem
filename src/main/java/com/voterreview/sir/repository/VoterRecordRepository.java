package com.voterreview.sir.repository;

import com.voterreview.sir.domain.VoterRecord;
import com.voterreview.sir.dto.DuplicateCandidate;
import com.voterreview.sir.dto.TransparencyRecord;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface VoterRecordRepository extends JpaRepository<VoterRecord, String> {

    @Query(value = """
            select
                voter_id as voterId,
                epic_number as epicNumber,
                full_name as fullName,
                relative_name as relativeName,
                ac_code as acCode,
                booth_number as boothNumber,
                similarity(full_name, :candidateName) as similarityScore
            from voter_records
            where similarity(full_name, :candidateName) > 0.85
            order by similarityScore desc
            """, nativeQuery = true)
    @NonNull List<@NonNull DuplicateCandidate> findNameMatches(@Param("candidateName") @NonNull String candidateName);

    @Query(value = """
            select
                v.voter_id as voterId,
                v.epic_number as epicNumber,
                v.full_name as fullName,
                v.relative_name as relativeName,
                v.ac_code as acCode,
                v.booth_number as boothNumber,
                exists (
                    select 1
                    from voter_records d
                    where d.voter_id <> v.voter_id
                      and d.ac_code = v.ac_code
                      and d.booth_number = v.booth_number
                      and similarity(d.full_name, v.full_name) > 0.85
                ) as confirmedDuplicates,
                v.status = 'SUSPENDED' as suspectedDeceased,
                exists (
                    select 1
                    from sir_revision_log l
                    where l.voter_id = v.voter_id
                      and l.change_type = 'MODIFICATION'
                      and l.field_changed in ('full_name', 'relative_name', 'age')
                ) as highRiskModifications
            from voter_records v
            where v.ac_code = :acCode
              and v.booth_number = :boothNumber
            order by v.full_name
            """, nativeQuery = true)
    @NonNull List<@NonNull TransparencyRecord> findTransparencyPayload(
            @Param("acCode") @NonNull String acCode,
            @Param("boothNumber") int boothNumber);
}
