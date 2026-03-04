package com.angelosisoufi.match_service.service;

import com.angelosisoufi.match_service.request.MatchCreateRequest;
import com.angelosisoufi.match_service.request.MatchUpdateRequest;
import com.angelosisoufi.match_service.response.MatchResponse;

import java.util.List;

public interface MatchService {

    MatchResponse create(MatchCreateRequest request);

    List<MatchResponse> findAll();

    MatchResponse findById(Long id);

    void update(Long id, MatchUpdateRequest request);

    void delete(Long id);
}
