-- V2: Insert dummy match and odds data

-- Football matches
INSERT INTO matches (id, description, match_date, match_time, team_a, team_b, sport)
VALUES (1, 'OSFP-PAO', '2025-04-15', '18:00', 'OSFP', 'PAO', 'FOOTBALL');

INSERT INTO matches (id, description, match_date, match_time, team_a, team_b, sport)
VALUES (2, 'AEK-PAOK', '2025-04-16', '20:30', 'AEK', 'PAOK', 'FOOTBALL');

INSERT INTO matches (id, description, match_date, match_time, team_a, team_b, sport)
VALUES (3, 'ARIS-OFI', '2025-04-17', '17:00', 'ARIS', 'OFI', 'FOOTBALL');

-- Basketball matches
INSERT INTO matches (id, description, match_date, match_time, team_a, team_b, sport)
VALUES (4, 'OSFP-PAO Basketball', '2025-04-18', '19:00', 'OSFP', 'PAO', 'BASKETBALL');

INSERT INTO matches (id, description, match_date, match_time, team_a, team_b, sport)
VALUES (5, 'AEK-PAOK Basketball', '2025-04-19', '21:00', 'AEK', 'PAOK', 'BASKETBALL');

-- Football odds (1 = home win, X = draw, 2 = away win)
INSERT INTO match_odds (match_id, specifier, odd) VALUES (1, '1', 1.50);
INSERT INTO match_odds (match_id, specifier, odd) VALUES (1, 'X', 3.75);
INSERT INTO match_odds (match_id, specifier, odd) VALUES (1, '2', 4.20);

INSERT INTO match_odds (match_id, specifier, odd) VALUES (2, '1', 2.10);
INSERT INTO match_odds (match_id, specifier, odd) VALUES (2, 'X', 3.30);
INSERT INTO match_odds (match_id, specifier, odd) VALUES (2, '2', 2.80);

INSERT INTO match_odds (match_id, specifier, odd) VALUES (3, '1', 1.85);
INSERT INTO match_odds (match_id, specifier, odd) VALUES (3, 'X', 3.50);
INSERT INTO match_odds (match_id, specifier, odd) VALUES (3, '2', 3.60);

-- Basketball odds (1 = home win, 2 = away win — no draw in basketball)
INSERT INTO match_odds (match_id, specifier, odd) VALUES (4, '1', 1.30);
INSERT INTO match_odds (match_id, specifier, odd) VALUES (4, '2', 3.10);

INSERT INTO match_odds (match_id, specifier, odd) VALUES (5, '1', 1.90);
INSERT INTO match_odds (match_id, specifier, odd) VALUES (5, '2', 1.85);

-- Reset sequences to continue after the manually inserted IDs
SELECT setval('matches_id_seq', (SELECT MAX(id) FROM matches));
SELECT setval('match_odds_id_seq', (SELECT MAX(id) FROM match_odds));
