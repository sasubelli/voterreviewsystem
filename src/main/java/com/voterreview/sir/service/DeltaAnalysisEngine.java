package com.voterreview.sir.service;

import com.voterreview.sir.dto.DeltaAnalysisResult;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeltaAnalysisEngine {

    private final JdbcTemplate jdbcTemplate;

    public DeltaAnalysisEngine(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public @NonNull DeltaAnalysisResult analyze(@NonNull List<@NonNull StageVoterRecord> incomingRecords,
            int revisionCycleYear) {
        jdbcTemplate.execute("""
                create temporary table if not exists incoming_voter_records (
                    voter_id varchar(20) primary key,
                    epic_number varchar(20) not null,
                    full_name varchar(150) not null,
                    relative_name varchar(150),
                    age int not null,
                    gender varchar(10),
                    ac_code varchar(10) not null,
                    booth_number int not null,
                    aadhaar_secure_token varchar(64),
                    status varchar(20)
                ) on commit drop
                """);
        jdbcTemplate.update("truncate table incoming_voter_records");
        jdbcTemplate.batchUpdate("""
                insert into incoming_voter_records (
                    voter_id, epic_number, full_name, relative_name, age, gender, ac_code,
                    booth_number, aadhaar_secure_token, status
                ) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, incomingRecords, 100, (ps, record) -> {
                    ps.setString(1, record.voterId());
                    ps.setString(2, record.epicNumber());
                    ps.setString(3, record.fullName());
                    ps.setString(4, record.relativeName());
                    ps.setInt(5, record.age());
                    ps.setString(6, record.gender());
                    ps.setString(7, record.acCode());
                    ps.setInt(8, record.boothNumber());
                    ps.setString(9, record.secureToken());
                    ps.setString(10, record.status());
                });

        List<String> changeTypes = jdbcTemplate.queryForList("""
                insert into sir_revision_log (
                    voter_id, revision_cycle_year, change_type, field_changed, old_value, new_value
                )
                select
                    coalesce(current.voter_id, incoming.voter_id),
                    ?,
                    case
                        when current.voter_id is null then 'ADDITION'
                        when incoming.voter_id is null then 'DELETION'
                        else 'MODIFICATION'
                    end,
                    diff.field_changed,
                    diff.old_value,
                    diff.new_value
                from voter_records current
                full outer join incoming_voter_records incoming
                  on current.voter_id = incoming.voter_id
                cross join lateral (
                    select 'record' as field_changed, null as old_value, incoming.epic_number as new_value
                    where current.voter_id is null
                    union all
                    select 'record', current.epic_number, null
                    where incoming.voter_id is null
                    union all
                    select 'full_name', current.full_name, incoming.full_name
                    where current.voter_id is not null and incoming.voter_id is not null
                      and current.full_name is distinct from incoming.full_name
                    union all
                    select 'relative_name', current.relative_name, incoming.relative_name
                    where current.voter_id is not null and incoming.voter_id is not null
                      and current.relative_name is distinct from incoming.relative_name
                    union all
                    select 'age', current.age::text, incoming.age::text
                    where current.voter_id is not null and incoming.voter_id is not null
                      and current.age is distinct from incoming.age
                    union all
                    select 'status', current.status, incoming.status
                    where current.voter_id is not null and incoming.voter_id is not null
                      and current.status is distinct from incoming.status
                ) diff
                returning change_type
                """, String.class, revisionCycleYear);

        jdbcTemplate.update("""
                insert into voter_records (
                    voter_id, epic_number, full_name, relative_name, age, gender, ac_code,
                    booth_number, aadhaar_secure_token, status
                )
                select voter_id, epic_number, full_name, relative_name, age, gender, ac_code,
                       booth_number, aadhaar_secure_token, status
                from incoming_voter_records
                on conflict (voter_id) do update set
                    epic_number = excluded.epic_number,
                    full_name = excluded.full_name,
                    relative_name = excluded.relative_name,
                    age = excluded.age,
                    gender = excluded.gender,
                    ac_code = excluded.ac_code,
                    booth_number = excluded.booth_number,
                    aadhaar_secure_token = excluded.aadhaar_secure_token,
                    status = excluded.status
                """);
        return new DeltaAnalysisResult(
                changeTypes.size(),
                count(changeTypes, "ADDITION"),
                count(changeTypes, "DELETION"),
                count(changeTypes, "MODIFICATION"));
    }

    private int count(@NonNull List<@NonNull String> values, @NonNull String expected) {
        return (int) values.stream().filter(expected::equals).count();
    }

    public record StageVoterRecord(
            @NonNull String voterId,
            @NonNull String epicNumber,
            @NonNull String fullName,
            String relativeName,
            int age,
            String gender,
            @NonNull String acCode,
            int boothNumber,
            String secureToken,
            @NonNull String status) {
    }
}
