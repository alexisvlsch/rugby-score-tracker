package org.ppke.itk.rugbyscoretracker.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TESTS 2 and 3 - the whole application is started (real security, real database from Docker)
 * and HTTP requests are simulated with MockMvc. The accounts come from the Flyway migration V3.
 * @Transactional: every change made by a test is rolled back at the end, the database stays clean.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MatchControllerTest {

    private static final String NEW_MATCH = """
            {"competitionId": 1, "round": 3, "kickoff": "2026-09-20T21:05:00",
             "homeTeamId": 13, "awayTeamId": 12, "status": "SCHEDULED"}
            """;

    @Autowired
    private MockMvc mockMvc;

    // ------------------------------------------------ TEST 2: security and roles

    @Test
    void anonymousUserGets401() throws Exception {
        mockMvc.perform(get("/api/matches"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userCannotCreateAMatch() throws Exception {
        mockMvc.perform(post("/api/matches").with(httpBasic("user", "user123"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_MATCH))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateAMatch() throws Exception {
        mockMvc.perform(post("/api/matches").with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_MATCH))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.homeTeam").value("Stade Toulousain"));
    }

    // ------------------------------------------------ TEST 3: pagination and sorting

    @Test
    void paginationRespectsLimitAndSort() throws Exception {
        String json = mockMvc.perform(get("/api/matches?limit=2&sort=kickoff,desc").with(httpBasic("user", "user123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.limit").value(2))
                .andExpect(jsonPath("$.page").value(0))
                .andReturn().getResponse().getContentAsString();

        // the first match must be at least as recent as the second one
        LocalDateTime first = LocalDateTime.parse(JsonPath.read(json, "$.content[0].kickoff"));
        LocalDateTime second = LocalDateTime.parse(JsonPath.read(json, "$.content[1].kickoff"));
        assertTrue(!first.isBefore(second));
    }
}
