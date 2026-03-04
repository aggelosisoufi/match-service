package com.angelosisoufi.match_service.service.impl;

import com.angelosisoufi.match_service.entity.Match;
import com.angelosisoufi.match_service.entity.MatchOdds;
import com.angelosisoufi.match_service.exception.EntityNotFoundException;
import com.angelosisoufi.match_service.mapper.MatchOddsMapper;
import com.angelosisoufi.match_service.repository.MatchOddsRepository;
import com.angelosisoufi.match_service.repository.MatchRepository;
import com.angelosisoufi.match_service.request.MatchOddsCreateRequest;
import com.angelosisoufi.match_service.request.MatchOddsUpdateRequest;
import com.angelosisoufi.match_service.response.MatchOddsResponse;
import com.angelosisoufi.match_service.service.MatchOddsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class MatchOddsServiceImpl implements MatchOddsService {

    private final MatchOddsRepository matchOddsRepository;
    private final MatchRepository matchRepository;
    private final MatchOddsMapper matchOddsMapper;

    @Override
    @Transactional
    public MatchOddsResponse create(Long matchId, MatchOddsCreateRequest request) {
        log.debug("Creating odds for match id: {}, specifier: {}", matchId, request.specifier());
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new EntityNotFoundException("Match", matchId));
        MatchOdds matchOdds = matchOddsMapper.toEntity(request);
        matchOdds.setMatch(match);
        MatchOdds saved = matchOddsRepository.save(matchOdds);
        log.info("Created match odds with id: {} for match id: {}", saved.getId(), matchId);
        return matchOddsMapper.toResponse(saved);
    }

    @Override
    public List<MatchOddsResponse> findByMatchId(Long matchId) {
        log.debug("Fetching odds for match id: {}", matchId);
        if (!matchRepository.existsById(matchId)) {
            throw new EntityNotFoundException("Match", matchId);
        }
        return matchOddsRepository.findByMatchId(matchId).stream()
                .map(view -> new MatchOddsResponse(view.getId(), view.getSpecifier(), view.getOdd(), matchId))
                .toList();
    }

    @Override
    public MatchOddsResponse findById(Long matchId, Long id) {
        log.debug("Fetching match odds with id: {} for match id: {}", id, matchId);
        MatchOdds matchOdds = matchOddsRepository.findByIdAndMatchId(id, matchId)
                .orElseThrow(() -> new EntityNotFoundException("MatchOdds", id));
        return matchOddsMapper.toResponse(matchOdds);
    }

    @Override
    @Transactional
    public void update(Long matchId, Long id, MatchOddsUpdateRequest request) {
        log.debug("Updating match odds with id: {} for match id: {}", id, matchId);
        MatchOdds matchOdds = matchOddsRepository.findByIdAndMatchId(id, matchId)
                .orElseThrow(() -> new EntityNotFoundException("MatchOdds", id));
        matchOddsMapper.updateEntity(request, matchOdds);
        matchOddsRepository.save(matchOdds);
        log.info("Updated match odds with id: {}", id);
    }

    @Override
    @Transactional
    public void delete(Long matchId, Long id) {
        log.debug("Deleting match odds with id: {} for match id: {}", id, matchId);
        MatchOdds matchOdds = matchOddsRepository.findByIdAndMatchId(id, matchId)
                .orElseThrow(() -> new EntityNotFoundException("MatchOdds", id));
        matchOddsRepository.delete(matchOdds);
        log.info("Deleted match odds with id: {}", id);
    }
}
