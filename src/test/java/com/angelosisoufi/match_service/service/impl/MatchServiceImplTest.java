package com.angelosisoufi.match_service.service.impl;

import com.angelosisoufi.match_service.entity.Match;
import com.angelosisoufi.match_service.entity.Sport;
import com.angelosisoufi.match_service.exception.EntityNotFoundException;
import com.angelosisoufi.match_service.mapper.MatchMapper;
import com.angelosisoufi.match_service.projection.MatchSummaryView;
import com.angelosisoufi.match_service.repository.MatchRepository;
import com.angelosisoufi.match_service.request.MatchCreateRequest;
import com.angelosisoufi.match_service.request.MatchUpdateRequest;
import com.angelosisoufi.match_service.response.MatchResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchServiceImplTest {

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private MatchMapper matchMapper;

    @InjectMocks
    private MatchServiceImpl matchService;

    private final LocalDate matchDate = LocalDate.of(2025, 4, 15);
    private final LocalTime matchTime = LocalTime.of(18, 0);

    @Test
    void create_shouldSaveAndReturnResponse() {
        MatchCreateRequest request = new MatchCreateRequest(
                "OSFP-PAO", matchDate, matchTime, "OSFP", "PAO", Sport.FOOTBALL);
        Match entity = Match.builder().id(1L).description("OSFP-PAO")
                .matchDate(matchDate).matchTime(matchTime)
                .teamA("OSFP").teamB("PAO").sport(Sport.FOOTBALL).build();
        MatchResponse expected = new MatchResponse(1L, "OSFP-PAO", matchDate, matchTime, "OSFP", "PAO", Sport.FOOTBALL);

        when(matchMapper.toEntity(request)).thenReturn(entity);
        when(matchRepository.save(entity)).thenReturn(entity);
        when(matchMapper.toResponse(entity)).thenReturn(expected);

        MatchResponse result = matchService.create(request);

        assertThat(result).isEqualTo(expected);
        verify(matchRepository).save(entity);
    }

    @Test
    void findAll_shouldReturnListOfResponses() {
        MatchSummaryView view = mock(MatchSummaryView.class);
        MatchResponse response = new MatchResponse(1L, "OSFP-PAO", matchDate, matchTime, "OSFP", "PAO", Sport.FOOTBALL);

        when(matchRepository.findAllProjectedBy()).thenReturn(List.of(view));
        when(matchMapper.toResponse(view)).thenReturn(response);

        List<MatchResponse> result = matchService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst()).isEqualTo(response);
    }

    @Test
    void findById_shouldReturnResponse_whenExists() {
        MatchSummaryView view = mock(MatchSummaryView.class);
        MatchResponse expected = new MatchResponse(1L, "OSFP-PAO", matchDate, matchTime, "OSFP", "PAO", Sport.FOOTBALL);

        when(matchRepository.findProjectedById(1L)).thenReturn(Optional.of(view));
        when(matchMapper.toResponse(view)).thenReturn(expected);

        MatchResponse result = matchService.findById(1L);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void findById_shouldThrowEntityNotFoundException_whenNotExists() {
        when(matchRepository.findProjectedById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchService.findById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Match with id 99 not found");
    }

    @Test
    void update_shouldUpdateMatch_whenExists() {
        Match entity = Match.builder().id(1L).description("OSFP-PAO")
                .matchDate(matchDate).matchTime(matchTime)
                .teamA("OSFP").teamB("PAO").sport(Sport.FOOTBALL).build();
        MatchUpdateRequest request = new MatchUpdateRequest(
                "OSFP-PAO Updated", matchDate, matchTime, "OSFP", "PAO", Sport.FOOTBALL);

        when(matchRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(matchRepository.save(entity)).thenReturn(entity);

        matchService.update(1L, request);

        verify(matchMapper).updateEntity(request, entity);
        verify(matchRepository).save(entity);
    }

    @Test
    void update_shouldThrowEntityNotFoundException_whenNotExists() {
        MatchUpdateRequest request = new MatchUpdateRequest(
                "OSFP-PAO", matchDate, matchTime, "OSFP", "PAO", Sport.FOOTBALL);

        when(matchRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchService.update(99L, request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Match with id 99 not found");
    }

    @Test
    void delete_shouldDeleteMatch_whenExists() {
        Match entity = Match.builder().id(1L).build();

        when(matchRepository.findById(1L)).thenReturn(Optional.of(entity));

        matchService.delete(1L);

        verify(matchRepository).delete(entity);
    }

    @Test
    void delete_shouldThrowEntityNotFoundException_whenNotExists() {
        when(matchRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchService.delete(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Match with id 99 not found");
    }
}
