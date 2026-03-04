package com.angelosisoufi.match_service.service;

import com.angelosisoufi.match_service.request.MatchOddsCreateRequest;
import com.angelosisoufi.match_service.request.MatchOddsUpdateRequest;
import com.angelosisoufi.match_service.response.MatchOddsResponse;

import java.util.List;

public interface MatchOddsService {

    MatchOddsResponse create(Long matchId, MatchOddsCreateRequest request);

    List<MatchOddsResponse> findByMatchId(Long matchId);

    MatchOddsResponse findById(Long matchId, Long id);

    void update(Long matchId, Long id, MatchOddsUpdateRequest request);

    void delete(Long matchId, Long id);
}
