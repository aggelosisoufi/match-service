package com.angelosisoufi.match_service.mapper;

import com.angelosisoufi.match_service.entity.Match;
import com.angelosisoufi.match_service.projection.MatchSummaryView;
import com.angelosisoufi.match_service.request.MatchCreateRequest;
import com.angelosisoufi.match_service.request.MatchUpdateRequest;
import com.angelosisoufi.match_service.response.MatchResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MatchMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "matchOdds", ignore = true)
    Match toEntity(MatchCreateRequest request);

    MatchResponse toResponse(Match entity);

    MatchResponse toResponse(MatchSummaryView projection);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "matchOdds", ignore = true)
    void updateEntity(MatchUpdateRequest request, @MappingTarget Match entity);
}
