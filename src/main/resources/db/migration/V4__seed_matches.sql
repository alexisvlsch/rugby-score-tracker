-- DEMO DATA: invented fixtures and scores so the standings are not empty at the demo.
-- These are NOT real Top 14 results.

INSERT INTO match (competition_id, home_team_id, away_team_id, round, kickoff,
                   home_score, away_score, home_tries, away_tries, status) VALUES
    -- round 1
    (1, 13, 5,  1, '2026-09-05 21:05', 27, 22, 3, 2, 'FINISHED'),  -- Toulouse 4, La Rochelle 1 (lost by 5)
    (1, 2,  12, 1, '2026-09-06 14:30', 38, 10, 5, 1, 'FINISHED'),  -- UBB 5 (4 tries more), Toulon 0
    (1, 1,  3,  1, '2026-09-06 16:35', 20, 20, 2, 2, 'FINISHED'),  -- draw: 2 each
    (1, 10, 11, 1, '2026-09-06 18:45', 18, 24, 1, 3, 'FINISHED'),  -- Stade Français 4, Racing 0
    (1, 4,  14, 1, '2026-09-07 16:30', 31, 13, 4, 1, 'FINISHED'),  -- Clermont 5, Vannes 0
    (1, 6,  8,  1, '2026-09-07 21:05', 16, 19, 1, 1, 'FINISHED'),  -- Pau 4, Lyon 1 (lost by 3)
    (1, 7,  9,  1, '2026-09-07 14:30', 25, 9,  2, 0, 'FINISHED'),  -- Montpellier 4, Perpignan 0
    -- round 2 (not played yet)
    (1, 5,  2,  2, '2026-09-13 21:05', NULL, NULL, NULL, NULL, 'SCHEDULED'),
    (1, 12, 13, 2, '2026-09-14 21:05', NULL, NULL, NULL, NULL, 'SCHEDULED'),
    (1, 3,  10, 2, '2026-09-13 16:35', NULL, NULL, NULL, NULL, 'SCHEDULED');
