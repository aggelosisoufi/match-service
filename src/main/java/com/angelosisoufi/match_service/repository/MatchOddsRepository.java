package com.angelosisoufi.match_service.repository;

import com.angelosisoufi.match_service.entity.MatchOdds;
import com.angelosisoufi.match_service.projection.MatchOddsView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchOddsRepository extends JpaRepository<MatchOdds, Long> {

    List<MatchOddsView> findByMatchId(Long matchId);

    Optional<MatchOdds> findByIdAndMatchId(Long id, Long matchId);
}
