-- V1: Create matches and match_odds tables

CREATE TABLE matches (
    id          BIGSERIAL    PRIMARY KEY,
    description VARCHAR(200) NOT NULL,
    match_date  DATE         NOT NULL,
    match_time  TIME         NOT NULL,
    team_a      VARCHAR(50)  NOT NULL,
    team_b      VARCHAR(50)  NOT NULL,
    sport       VARCHAR(20)  NOT NULL
);

CREATE TABLE match_odds (
    id        BIGSERIAL     PRIMARY KEY,
    match_id  BIGINT        NOT NULL REFERENCES matches(id) ON DELETE CASCADE,
    specifier VARCHAR(10)   NOT NULL,
    odd       NUMERIC(10,2) NOT NULL,
    CONSTRAINT uk_match_odds_match_specifier UNIQUE (match_id, specifier)
);
