package com.angelosisoufi.match_service.service.impl;

import com.angelosisoufi.match_service.entity.Match;
import com.angelosisoufi.match_service.exception.EntityNotFoundException;
import com.angelosisoufi.match_service.mapper.MatchMapper;
import com.angelosisoufi.match_service.repository.MatchRepository;
import com.angelosisoufi.match_service.request.MatchCreateRequest;
import com.angelosisoufi.match_service.request.MatchUpdateRequest;
import com.angelosisoufi.match_service.response.MatchResponse;
import com.angelosisoufi.match_service.service.MatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class MatchServiceImpl implements MatchService {

    private final MatchRepository matchRepository;
    private final MatchMapper matchMapper;

    @Override
    @Transactional
    public MatchResponse create(MatchCreateRequest request) {
        log.debug("Creating match: {} vs {}", request.teamA(), request.teamB());
        Match match = matchMapper.toEntity(request);
        Match saved = matchRepository.save(match);
        log.info("Created match with id: {}", saved.getId());
        return matchMapper.toResponse(saved);
    }

    @Override
    public List<MatchResponse> findAll() {
        log.debug("Fetching all matches");
        return matchRepository.findAllProjectedBy().stream()
                .map(matchMapper::toResponse)
                .toList();
    }

    @Override
    public MatchResponse findById(Long id) {
        log.debug("Fetching match with id: {}", id);
        return matchRepository.findProjectedById(id)
                .map(matchMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Match", id));
    }

    @Override
    @Transactional
    public void update(Long id, MatchUpdateRequest request) {
        log.debug("Updating match with id: {}", id);
        Match match = matchRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Match", id));
        matchMapper.updateEntity(request, match);
        matchRepository.save(match);
        log.info("Updated match with id: {}", id);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.debug("Deleting match with id: {}", id);
        Match match = matchRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Match", id));
        matchRepository.delete(match);
        log.info("Deleted match with id: {}", id);
    }
}
