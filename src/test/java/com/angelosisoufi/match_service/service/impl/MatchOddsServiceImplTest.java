package com.angelosisoufi.match_service.service.impl;

import com.angelosisoufi.match_service.entity.Match;
import com.angelosisoufi.match_service.entity.MatchOdds;
import com.angelosisoufi.match_service.entity.Sport;
import com.angelosisoufi.match_service.exception.EntityNotFoundException;
import com.angelosisoufi.match_service.mapper.MatchOddsMapper;
import com.angelosisoufi.match_service.projection.MatchOddsView;
import com.angelosisoufi.match_service.repository.MatchOddsRepository;
import com.angelosisoufi.match_service.repository.MatchRepository;
import com.angelosisoufi.match_service.request.MatchOddsCreateRequest;
import com.angelosisoufi.match_service.request.MatchOddsUpdateRequest;
import com.angelosisoufi.match_service.response.MatchOddsResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchOddsServiceImplTest {

    @Mock
    private MatchOddsRepository matchOddsRepository;

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private MatchOddsMapper matchOddsMapper;

    @InjectMocks
    private MatchOddsServiceImpl matchOddsService;

    @Test
    void create_shouldSaveAndReturnResponse_whenMatchExists() {
        Match match = Match.builder().id(1L).sport(Sport.FOOTBALL).build();
        MatchOddsCreateRequest request = new MatchOddsCreateRequest("X", BigDecimal.valueOf(1.50));
        MatchOdds entity = MatchOdds.builder().specifier("X").odd(BigDecimal.valueOf(1.50)).build();
        MatchOdds saved = MatchOdds.builder().id(1L).match(match).specifier("X").odd(BigDecimal.valueOf(1.50)).build();
        MatchOddsResponse expected = new MatchOddsResponse(1L, "X", BigDecimal.valueOf(1.50), 1L);

        when(matchRepository.findById(1L)).thenReturn(Optional.of(match));
        when(matchOddsMapper.toEntity(request)).thenReturn(entity);
        when(matchOddsRepository.save(entity)).thenReturn(saved);
        when(matchOddsMapper.toResponse(saved)).thenReturn(expected);

        MatchOddsResponse result = matchOddsService.create(1L, request);

        assertThat(result).isEqualTo(expected);
        verify(matchOddsRepository).save(entity);
    }

    @Test
    void create_shouldThrowEntityNotFoundException_whenMatchNotExists() {
        MatchOddsCreateRequest request = new MatchOddsCreateRequest("X", BigDecimal.valueOf(1.50));

        when(matchRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchOddsService.create(99L, request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Match with id 99 not found");
    }

    @Test
    void findByMatchId_shouldReturnList_whenMatchExists() {
        MatchOddsView view = mock(MatchOddsView.class);
        when(view.getId()).thenReturn(1L);
        when(view.getSpecifier()).thenReturn("X");
        when(view.getOdd()).thenReturn(BigDecimal.valueOf(1.50));

        when(matchRepository.existsById(1L)).thenReturn(true);
        when(matchOddsRepository.findByMatchId(1L)).thenReturn(List.of(view));

        List<MatchOddsResponse> result = matchOddsService.findByMatchId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().specifier()).isEqualTo("X");
        assertThat(result.getFirst().matchId()).isEqualTo(1L);
    }

    @Test
    void findByMatchId_shouldThrowEntityNotFoundException_whenMatchNotExists() {
        when(matchRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> matchOddsService.findByMatchId(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Match with id 99 not found");
    }

    @Test
    void findById_shouldReturnResponse_whenExists() {
        Match match = Match.builder().id(1L).build();
        MatchOdds entity = MatchOdds.builder().id(1L).match(match).specifier("X").odd(BigDecimal.valueOf(1.50)).build();
        MatchOddsResponse expected = new MatchOddsResponse(1L, "X", BigDecimal.valueOf(1.50), 1L);

        when(matchOddsRepository.findByIdAndMatchId(1L, 1L)).thenReturn(Optional.of(entity));
        when(matchOddsMapper.toResponse(entity)).thenReturn(expected);

        MatchOddsResponse result = matchOddsService.findById(1L, 1L);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void findById_shouldThrowEntityNotFoundException_whenNotExists() {
        when(matchOddsRepository.findByIdAndMatchId(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchOddsService.findById(1L, 99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("MatchOdds with id 99 not found");
    }

    @Test
    void findById_shouldThrowEntityNotFoundException_whenOddsBelongsToDifferentMatch() {
        when(matchOddsRepository.findByIdAndMatchId(1L, 99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchOddsService.findById(99L, 1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("MatchOdds with id 1 not found");
    }

    @Test
    void update_shouldUpdateOdds_whenExists() {
        Match match = Match.builder().id(1L).build();
        MatchOdds entity = MatchOdds.builder().id(1L).match(match).specifier("X").odd(BigDecimal.valueOf(1.50)).build();
        MatchOddsUpdateRequest request = new MatchOddsUpdateRequest("1", BigDecimal.valueOf(2.10));

        when(matchOddsRepository.findByIdAndMatchId(1L, 1L)).thenReturn(Optional.of(entity));
        when(matchOddsRepository.save(entity)).thenReturn(entity);

        matchOddsService.update(1L, 1L, request);

        verify(matchOddsMapper).updateEntity(request, entity);
        verify(matchOddsRepository).save(entity);
    }

    @Test
    void update_shouldThrowEntityNotFoundException_whenOddsBelongsToDifferentMatch() {
        MatchOddsUpdateRequest request = new MatchOddsUpdateRequest("1", BigDecimal.valueOf(2.10));
        when(matchOddsRepository.findByIdAndMatchId(1L, 99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchOddsService.update(99L, 1L, request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("MatchOdds with id 1 not found");

        verify(matchOddsMapper, never()).updateEntity(any(), any());
        verify(matchOddsRepository, never()).save(any());
    }

    @Test
    void delete_shouldDeleteOdds_whenExists() {
        Match match = Match.builder().id(1L).build();
        MatchOdds entity = MatchOdds.builder().id(1L).match(match).build();

        when(matchOddsRepository.findByIdAndMatchId(1L, 1L)).thenReturn(Optional.of(entity));

        matchOddsService.delete(1L, 1L);

        verify(matchOddsRepository).delete(entity);
    }

    @Test
    void delete_shouldThrowEntityNotFoundException_whenOddsBelongsToDifferentMatch() {
        when(matchOddsRepository.findByIdAndMatchId(1L, 99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchOddsService.delete(99L, 1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("MatchOdds with id 1 not found");

        verify(matchOddsRepository, never()).delete(any());
    }
}
