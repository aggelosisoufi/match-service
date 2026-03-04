package com.angelosisoufi.match_service.controller;

import com.angelosisoufi.match_service.request.MatchOddsCreateRequest;
import com.angelosisoufi.match_service.request.MatchOddsUpdateRequest;
import com.angelosisoufi.match_service.response.MatchOddsResponse;
import com.angelosisoufi.match_service.service.MatchOddsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/matches/{matchId}/odds")
@RequiredArgsConstructor
@Tag(name = "Match Odds", description = "Match odds management endpoints")
public class MatchOddsController {

    private final MatchOddsService matchOddsService;

    @PostMapping
    @Operation(summary = "Create odds for a match",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(examples = @ExampleObject(value = """
                            {
                              "specifier": "X",
                              "odd": 1.50
                            }
                            """))),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Odds created",
                            content = @Content(schema = @Schema(implementation = MatchOddsResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Match not found",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "Duplicate specifier for match",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            })
    public ResponseEntity<MatchOddsResponse> create(@PathVariable Long matchId,
                                                     @Valid @RequestBody MatchOddsCreateRequest request) {
        MatchOddsResponse response = matchOddsService.create(matchId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(summary = "Get all odds for a match",
            responses = {
                    @ApiResponse(responseCode = "200", description = "List of odds"),
                    @ApiResponse(responseCode = "404", description = "Match not found",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            })
    public ResponseEntity<List<MatchOddsResponse>> findByMatchId(@PathVariable Long matchId) {
        return ResponseEntity.ok(matchOddsService.findByMatchId(matchId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get odds by ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Odds found",
                            content = @Content(schema = @Schema(implementation = MatchOddsResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Odds not found",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            })
    public ResponseEntity<MatchOddsResponse> findById(@PathVariable Long matchId,
                                                       @PathVariable Long id) {
        return ResponseEntity.ok(matchOddsService.findById(matchId, id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update odds",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(examples = @ExampleObject(value = """
                            {
                              "specifier": "1",
                              "odd": 2.10
                            }
                            """))),
            responses = {
                    @ApiResponse(responseCode = "204", description = "Odds updated"),
                    @ApiResponse(responseCode = "404", description = "Odds not found",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            })
    public ResponseEntity<Void> update(@PathVariable Long matchId,
                                       @PathVariable Long id,
                                       @Valid @RequestBody MatchOddsUpdateRequest request) {
        matchOddsService.update(matchId, id, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete odds",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Odds deleted"),
                    @ApiResponse(responseCode = "404", description = "Odds not found",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            })
    public ResponseEntity<Void> delete(@PathVariable Long matchId,
                                        @PathVariable Long id) {
        matchOddsService.delete(matchId, id);
        return ResponseEntity.noContent().build();
    }
}
