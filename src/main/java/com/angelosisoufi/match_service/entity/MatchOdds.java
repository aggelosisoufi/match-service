package com.angelosisoufi.match_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "match_odds",
       uniqueConstraints = @UniqueConstraint(
           columnNames = {"match_id", "specifier"},
           name = "uk_match_odds_match_specifier"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchOdds {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @Column(nullable = false, length = 10)
    private String specifier;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal odd;
}
