package com.angelosisoufi.match_service.controller;

import com.angelosisoufi.match_service.request.MatchCreateRequest;
import com.angelosisoufi.match_service.request.MatchUpdateRequest;
import com.angelosisoufi.match_service.response.MatchResponse;
import com.angelosisoufi.match_service.service.MatchService;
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
@RequestMapping("/api/v1/matches")
@RequiredArgsConstructor
@Tag(name = "Matches", description = "Match management endpoints")
public class MatchController {

    private final MatchService matchService;

    @PostMapping
    @Operation(summary = "Create a new match",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(examples = @ExampleObject(value = """
                            {
                              "description": "OSFP-PAO",
                              "matchDate": "2025-04-15",
                              "matchTime": "18:00",
                              "teamA": "OSFP",
                              "teamB": "PAO",
                              "sport": "FOOTBALL"
                            }
                            """))),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Match created",
                            content = @Content(schema = @Schema(implementation = MatchResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            })
    public ResponseEntity<MatchResponse> create(@Valid @RequestBody MatchCreateRequest request) {
        MatchResponse response = matchService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(summary = "Get all matches",
            responses = @ApiResponse(responseCode = "200", description = "List of matches"))
    public ResponseEntity<List<MatchResponse>> findAll() {
        return ResponseEntity.ok(matchService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a match by ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Match found",
                            content = @Content(schema = @Schema(implementation = MatchResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Match not found",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            })
    public ResponseEntity<MatchResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(matchService.findById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a match",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(examples = @ExampleObject(value = """
                            {
                              "description": "OSFP-PAO",
                              "matchDate": "2025-04-15",
                              "matchTime": "20:00",
                              "teamA": "OSFP",
                              "teamB": "PAO",
                              "sport": "FOOTBALL"
                            }
                            """))),
            responses = {
                    @ApiResponse(responseCode = "204", description = "Match updated"),
                    @ApiResponse(responseCode = "404", description = "Match not found",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            })
    public ResponseEntity<Void> update(@PathVariable Long id,
                                       @Valid @RequestBody MatchUpdateRequest request) {
        matchService.update(id, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a match",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Match deleted"),
                    @ApiResponse(responseCode = "404", description = "Match not found",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        matchService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
