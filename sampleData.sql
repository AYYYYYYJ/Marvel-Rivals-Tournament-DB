-- 2 factions with 6 players each
-- 6 heroes and 3 maps
-- 2 tournament rulesets
-- 2 scrims with 2 games each
-- 12 draft actions
-- 48 player performance records (12 players * 4 games)
-- 3 hero synergies

BEGIN;

--2 factions
INSERT INTO FACTION
(faction_id, team_name, tag, region, coach_name, created_date)
VALUES
(1, 'Titan Esports', 'TITAN', 'North America', 'Alex Morgan', '2025-01-10'),
(2, 'Shadow Syndicate', 'SHDW', 'North America', 'Chris Lee', '2025-02-15');


-- 6 players per faction
INSERT INTO PLAYER
(player_id, in_game_name, tagline, discord_handle, primary_role, faction_id)
VALUES
-- Titan Esports
(1, 'Phantom', 'TITAN', 'phantom#1001', 'Duelist', 1),
(2, 'Vortex', 'TITAN', 'vortex#1002', 'Vanguard', 1),
(3, 'Nova', 'TITAN', 'nova#1003', 'Strategist', 1),
(4, 'Blaze', 'TITAN', 'blaze#1004', 'Duelist', 1),
(5, 'Sentinel', 'TITAN', 'sentinel#1005', 'Vanguard', 1),
(6, 'Echo', 'TITAN', 'echo#1006', 'Strategist', 1),

-- Shadow Syndicate
(7, 'Reaper', 'SHDW', 'reaper#2001', 'Duelist', 2),
(8, 'Onyx', 'SHDW', 'onyx#2002', 'Vanguard', 2),
(9, 'Mirage', 'SHDW', 'mirage#2003', 'Strategist', 2),
(10, 'Venom', 'SHDW', 'venom#2004', 'Duelist', 2),
(11, 'Ghost', 'SHDW', 'ghost#2005', 'Vanguard', 2),
(12, 'Cipher', 'SHDW', 'cipher#2006', 'Strategist', 2);


-- 6 heroes
INSERT INTO HERO
(hero_id, hero_name, role, attack_type)
VALUES
(1, 'Spider-Man', 'Duelist', 'Melee'),
(2, 'Iron Man', 'Duelist', 'Projectile'),
(3, 'Luna Snow', 'Strategist', 'Projectile'),
(4, 'Doctor Strange', 'Vanguard', 'Projectile'),
(5, 'Magneto', 'Vanguard', 'Projectile'),
(6, 'Hawkeye', 'Duelist', 'Projectile');


-- 3 maps
INSERT INTO MAP
(map_id, map_name, game_mode)
VALUES
(1, 'Tokyo 2099', 'Domination'),
(2, 'Yggsgard', 'Convoy'),
(3, 'Wakanda', 'Convergence');


-- ruleset
INSERT INTO TOURNAMENT_RULESET
(ruleset_id, format_name, bans_per_team, protects_per_team, description)
VALUES
(1, 'Standard Draft', 1, 1,
 'Each team gets one ban and one protection.'),

(2, 'Extended Draft', 2, 2,
 'Each team gets two bans and two protections.');



-- scrim sets
INSERT INTO SCRIM_SET
(scrim_id, ruleset_id, scheduled_date,
 host_faction_id, opponent_faction_id, total_games, notes)
VALUES
(1, 1, '2026-11-10 18:00:00', 1, 2, 2,
 'Titan Esports VS Shadow Syndicate'),

(2, 2, '2026-11-12 19:00:00', 2, 1, 2,
 'Shadow Syndicate VS Titan Esports');


-- map_game
INSERT INTO MAP_GAME
(game_id, scrim_id, map_id, game_number,
 winning_faction_id, duration_seconds)
VALUES
(1, 1, 1, 1, 1, 720),
(2, 1, 2, 2, 2, 845),
(3, 2, 3, 1, 2, 690),
(4, 2, 1, 2, 1, 910);


-- map_hero_action
INSERT INTO MAP_HERO_ACTION
(game_id, faction_id, hero_id, action_type, action_order)
VALUES
-- game 1
(1, 1, 3, 'BAN', 1),
(1, 1, 2, 'PROTECT', 2),
(1, 2, 4, 'BAN', 1),
(1, 2, 1, 'PROTECT', 2),

-- game 2
(2, 1, 5, 'BAN', 1),
(2, 1, 1, 'PROTECT', 2),
(2, 2, 6, 'BAN', 1),
(2, 2, 3, 'PROTECT', 2),

-- game 3
(3, 2, 1, 'BAN', 1),
(3, 2, 4, 'PROTECT', 2),
(3, 1, 2, 'BAN', 1),
(3, 1, 5, 'PROTECT', 2),

-- game 4
(4, 2, 6, 'BAN', 1),
(4, 2, 3, 'PROTECT', 2),
(4, 1, 4, 'BAN', 1),
(4, 1, 1, 'PROTECT', 2);



-- (random numbers for everything except perf_id, game_id, player_id, and hero_id.)
INSERT INTO PLAYER_MAP_PERF
(perf_id, game_id, player_id, hero_id,
 eliminations, deaths, assists, damage_dealt,
 damage_mitigated, healing_done, object_time_seconds)
VALUES

-- Game 1: Titan Esports
(1, 1, 1, 1, 15, 4, 6, 2500, 300, 100, 80),
(2, 1, 2, 4, 8, 5, 10, 1800, 1200, 200, 100),
(3, 1, 3, 3, 5, 3, 15, 1200, 200, 1800, 120),
(4, 1, 4, 2, 12, 6, 5, 2300, 200, 100, 70),
(5, 1, 5, 5, 7, 4, 8, 1600, 1000, 150, 90),
(6, 1, 6, 3, 4, 5, 12, 1100, 250, 1600, 110),

-- Game 1: Shadow Syndicate
(7, 1, 7, 2, 14, 5, 6, 2400, 300, 100, 85),
(8, 1, 8, 4, 9, 4, 11, 1900, 1100, 200, 95),
(9, 1, 9, 3, 6, 4, 14, 1300, 300, 1700, 115),
(10, 1, 10, 1, 10, 5, 7, 2100, 250, 100, 75),
(11, 1, 11, 5, 8, 6, 9, 1750, 950, 200, 100),
(12, 1, 12, 3, 5, 3, 13, 1250, 250, 1750, 125),

-- Game 2: Titan Esports
(13, 2, 1, 2, 10, 5, 7, 2100, 250, 100, 75),
(14, 2, 2, 4, 9, 4, 11, 1900, 1100, 200, 95),
(15, 2, 3, 3, 6, 4, 14, 1300, 300, 1700, 115),
(16, 2, 4, 1, 14, 5, 6, 2400, 300, 100, 85),
(17, 2, 5, 5, 8, 6, 9, 1750, 950, 200, 100),
(18, 2, 6, 3, 5, 3, 13, 1250, 250, 1750, 125),

-- Game 2: Shadow Syndicate
(19, 2, 7, 1, 13, 4, 8, 2350, 300, 100, 90),
(20, 2, 8, 4, 7, 5, 12, 1650, 1050, 250, 105),
(21, 2, 9, 3, 5, 4, 16, 1150, 200, 1850, 130),
(22, 2, 10, 2, 11, 6, 6, 2200, 250, 100, 80),
(23, 2, 11, 5, 9, 5, 10, 1800, 1100, 200, 95),
(24, 2, 12, 3, 6, 3, 14, 1350, 300, 1650, 120),

-- Game 3: Shadow Syndicate
(25, 3, 7, 2, 12, 5, 7, 2250, 300, 100, 85),
(26, 3, 8, 4, 8, 4, 12, 1750, 1100, 200, 100),
(27, 3, 9, 3, 6, 3, 15, 1250, 250, 1800, 120),
(28, 3, 10, 1, 15, 6, 5, 2450, 250, 100, 75),
(29, 3, 11, 5, 7, 5, 9, 1600, 950, 200, 105),
(30, 3, 12, 3, 5, 4, 13, 1200, 300, 1700, 115),

-- Game 3: Titan Esports
(31, 3, 1, 1, 14, 4, 7, 2400, 300, 100, 90),
(32, 3, 2, 4, 9, 5, 10, 1850, 1150, 200, 100),
(33, 3, 3, 3, 7, 3, 16, 1400, 250, 1900, 125),
(34, 3, 4, 2, 11, 6, 6, 2200, 250, 100, 80),
(35, 3, 5, 5, 8, 4, 11, 1700, 1000, 200, 95),
(36, 3, 6, 3, 5, 4, 14, 1250, 300, 1750, 120),

-- Game 4: Shadow Syndicate
(37, 4, 7, 1, 13, 5, 7, 2300, 300, 100, 85),
(38, 4, 8, 4, 9, 4, 11, 1900, 1200, 200, 100),
(39, 4, 9, 3, 5, 3, 15, 1200, 250, 1800, 125),
(40, 4, 10, 2, 12, 6, 6, 2250, 250, 100, 80),
(41, 4, 11, 5, 8, 5, 10, 1750, 1050, 200, 95),
(42, 4, 12, 3, 6, 4, 14, 1300, 300, 1700, 115),

-- Game 4: Titan Esports
(43, 4, 1, 2, 15, 4, 8, 2500, 300, 100, 90),
(44, 4, 2, 4, 10, 5, 12, 2000, 1200, 250, 105),
(45, 4, 3, 3, 7, 3, 17, 1450, 250, 1950, 130),
(46, 4, 4, 1, 12, 5, 7, 2300, 300, 100, 85),
(47, 4, 5, 5, 9, 4, 11, 1850, 1100, 200, 100),
(48, 4, 6, 3, 6, 4, 15, 1350, 300, 1800, 120);



-- fake hero synergies
INSERT INTO HERO_SYNERGY
(synergy_id, primary_hero_id, partner_hero_id,
 synergy_name, description)
VALUES
(1, 1, 3, 'Agile Support',
 'Spider-Man benefits from Luna Snow healing and support.'),

(2, 2, 4, 'Air Superiority',
 'Iron Man and Doctor Strange combine ranged damage and protection.'),

(3, 5, 6, 'Defensive Pressure',
 'Magneto provides protection while Hawkeye applies ranged pressure.');


COMMIT;
