package com.angelosisoufi.match_service.repository;

import com.angelosisoufi.match_service.entity.Match;
import com.angelosisoufi.match_service.projection.MatchSummaryView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {

    List<MatchSummaryView> findAllProjectedBy();

    Optional<MatchSummaryView> findProjectedById(Long id);
}
