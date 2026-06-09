package com.voterreview.sir.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class VoterListComparisonServiceTest {

    private final VoterListComparisonService service = new VoterListComparisonService();

    @Test
    void comparesOldAndNewListsWithSummaryAndReasons() throws Exception {
        String oldList = """
                voter_id,epic_number,full_name,relative_name,age,gender,ac_code,booth_number,status
                V001,E001,Asha Rao,Ravi Rao,38,F,AC01,10,ACTIVE
                V002,E002,Manoj Sen,Kiran Sen,44,M,AC01,10,ACTIVE
                V003,E003,Leela Das,Amal Das,51,F,AC01,10,ACTIVE
                """;
        String newList = """
                voter_id,epic_number,full_name,relative_name,age,gender,ac_code,booth_number,status
                V001,E001,Asha Rao,Ravi Rao,38,F,AC01,10,ACTIVE
                V002,E002,Manoj Sen,Kiran Sen,45,M,AC01,11,ACTIVE
                V004,E004,Nina Paul,Dev Paul,29,F,AC01,10,ACTIVE
                """;

        var result = service.compare(stream(oldList), stream(newList));

        assertThat(result.summary().oldRecords()).isEqualTo(3);
        assertThat(result.summary().newRecords()).isEqualTo(3);
        assertThat(result.summary().additions()).isEqualTo(1);
        assertThat(result.summary().deletions()).isEqualTo(1);
        assertThat(result.summary().modifications()).isEqualTo(1);
        assertThat(result.summary().unchanged()).isEqualTo(1);
        assertThat(result.changes()).hasSize(3);
        assertThat(result.changes())
                .anySatisfy(change -> {
                    assertThat(change.voterId()).isEqualTo("V002");
                    assertThat(change.changeType()).isEqualTo("MODIFICATION");
                    assertThat(change.reason()).contains("age", "booth_number");
                    assertThat(change.differences()).extracting("field").containsExactly("age", "booth_number");
                })
                .anySatisfy(change -> {
                    assertThat(change.voterId()).isEqualTo("V003");
                    assertThat(change.changeType()).isEqualTo("DELETION");
                })
                .anySatisfy(change -> {
                    assertThat(change.voterId()).isEqualTo("V004");
                    assertThat(change.changeType()).isEqualTo("ADDITION");
                });
    }

    private ByteArrayInputStream stream(String value) {
        return new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8));
    }
}
