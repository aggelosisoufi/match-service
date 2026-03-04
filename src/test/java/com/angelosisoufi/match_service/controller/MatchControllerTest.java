package com.angelosisoufi.match_service.controller;

import com.angelosisoufi.match_service.entity.Sport;
import com.angelosisoufi.match_service.exception.EntityNotFoundException;
import com.angelosisoufi.match_service.response.MatchResponse;
import com.angelosisoufi.match_service.service.MatchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MatchController.class)
class MatchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MatchService matchService;

    private final LocalDate matchDate = LocalDate.of(2025, 4, 15);
    private final LocalTime matchTime = LocalTime.of(18, 0);

    @Test
    void create_shouldReturn201WithLocationHeader() throws Exception {
        MatchResponse response = new MatchResponse(1L, "OSFP-PAO", matchDate, matchTime, "OSFP", "PAO", Sport.FOOTBALL);
        when(matchService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "OSFP-PAO",
                                  "matchDate": "2025-04-15",
                                  "matchTime": "18:00",
                                  "teamA": "OSFP",
                                  "teamB": "PAO",
                                  "sport": "FOOTBALL"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("OSFP-PAO"))
                .andExpect(jsonPath("$.teamA").value("OSFP"))
                .andExpect(jsonPath("$.sport").value("FOOTBALL"));
    }

    @Test
    void create_shouldReturn400_whenValidationFails() throws Exception {
        mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "",
                                  "teamA": "",
                                  "teamB": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.fieldErrors").isMap());
    }

    @Test
    void findAll_shouldReturn200WithList() throws Exception {
        MatchResponse response = new MatchResponse(1L, "OSFP-PAO", matchDate, matchTime, "OSFP", "PAO", Sport.FOOTBALL);
        when(matchService.findAll()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void findById_shouldReturn200() throws Exception {
        MatchResponse response = new MatchResponse(1L, "OSFP-PAO", matchDate, matchTime, "OSFP", "PAO", Sport.FOOTBALL);
        when(matchService.findById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/matches/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("OSFP-PAO"));
    }

    @Test
    void findById_shouldReturn404_whenNotFound() throws Exception {
        when(matchService.findById(99L)).thenThrow(new EntityNotFoundException("Match", 99L));

        mockMvc.perform(get("/api/v1/matches/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail").value("Match with id 99 not found"));
    }

    @Test
    void update_shouldReturn204() throws Exception {
        doNothing().when(matchService).update(eq(1L), any());

        mockMvc.perform(put("/api/v1/matches/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "OSFP-PAO Updated",
                                  "matchDate": "2025-04-15",
                                  "matchTime": "20:00",
                                  "teamA": "OSFP",
                                  "teamB": "PAO",
                                  "sport": "FOOTBALL"
                                }
                                """))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        doNothing().when(matchService).delete(1L);

        mockMvc.perform(delete("/api/v1/matches/1"))
                .andExpect(status().isNoContent());
    }
}
