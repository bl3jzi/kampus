package pl.bl3jzi.kampus.round;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import pl.bl3jzi.kampus.IntegrationTest;

class RoundApiTest extends IntegrationTest {

    private static final String ROUNDS_URL = "/api/admin/rounds";
    private static final String STARTS_AT = "2027-02-01T00:00:00Z";
    private static final String ENDS_AT = "2027-02-08T00:00:00Z";

    @Autowired
    private EnrollmentRoundRepository roundRepository;

    @Test
    void createsRound() throws Exception {
        // given
        String request = roundJson("Tura 1", STARTS_AT, ENDS_AT);

        // when
        ResultActions result = mockMvc.perform(
                post(ROUNDS_URL).contentType(MediaType.APPLICATION_JSON).content(request));

        // then
        result.andExpect(status().isCreated())
                .andExpect(header().string("Location", ROUNDS_URL + "/1"))
                .andExpect(jsonPath("$.name").value("Tura 1"))
                .andExpect(jsonPath("$.startsAt").value(STARTS_AT))
                .andExpect(jsonPath("$.endsAt").value(ENDS_AT));
    }

    @Test
    void rejectsRoundEndingBeforeStart() throws Exception {
        // given
        String request = roundJson("Tura 1", ENDS_AT, STARTS_AT);

        // when
        ResultActions result = mockMvc.perform(
                post(ROUNDS_URL).contentType(MediaType.APPLICATION_JSON).content(request));

        // then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].field").value("periodValid"));
    }

    @Test
    void updatesRound() throws Exception {
        // given
        EnrollmentRound round = roundRepository.save(
                new EnrollmentRound("Tura 1", Instant.parse(STARTS_AT), Instant.parse(ENDS_AT)));
        String request = roundJson("Tura 2", STARTS_AT, "2027-02-10T00:00:00Z");

        // when
        mockMvc.perform(put(ROUNDS_URL + "/{id}", round.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk());

        // then
        mockMvc.perform(get(ROUNDS_URL + "/{id}", round.getId()))
                .andExpect(jsonPath("$.name").value("Tura 2"))
                .andExpect(jsonPath("$.endsAt").value("2027-02-10T00:00:00Z"));
    }

    private String roundJson(String name, String startsAt, String endsAt) {
        return """
                {"name": "%s", "startsAt": "%s", "endsAt": "%s"}
                """.formatted(name, startsAt, endsAt);
    }
}
