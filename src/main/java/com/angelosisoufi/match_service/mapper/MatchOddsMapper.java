package com.angelosisoufi.match_service.mapper;

import com.angelosisoufi.match_service.entity.MatchOdds;
import com.angelosisoufi.match_service.request.MatchOddsCreateRequest;
import com.angelosisoufi.match_service.request.MatchOddsUpdateRequest;
import com.angelosisoufi.match_service.response.MatchOddsResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MatchOddsMapper {

    @Mapping(target = "match", ignore = true)
    @Mapping(target = "id", ignore = true)
    MatchOdds toEntity(MatchOddsCreateRequest request);

    @Mapping(source = "match.id", target = "matchId")
    MatchOddsResponse toResponse(MatchOdds entity);

    @Mapping(target = "match", ignore = true)
    @Mapping(target = "id", ignore = true)
    void updateEntity(MatchOddsUpdateRequest request, @MappingTarget MatchOdds entity);
}
