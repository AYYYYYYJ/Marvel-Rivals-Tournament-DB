DROP TABLE IF EXISTS HERO_SYNERGY CASCADE;
DROP TABLE IF EXISTS PLAYER_MAP_PERF CASCADE;
DROP TABLE IF EXISTS MAP_HERO_ACTION CASCADE;
DROP TABLE IF EXISTS MAP_GAME CASCADE;
DROP TABLE IF EXISTS SCRIM_SET CASCADE;
DROP TABLE IF EXISTS TOURNAMENT_RULESET CASCADE;
DROP TABLE IF EXISTS MAP CASCADE;
DROP TABLE IF EXISTS HERO CASCADE;
DROP TABLE IF EXISTS PLAYER CASCADE;
DROP TABLE IF EXISTS FACTION CASCADE;

CREATE TABLE FACTION (
    faction_id      SERIAL PRIMARY KEY,
    team_name       VARCHAR(100) NOT NULL UNIQUE,
    tag             VARCHAR(10) NOT NULL,
    region          VARCHAR(30) NOT NULL,
    coach_name      VARCHAR(100),
    created_date    DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE PLAYER (
    player_id       SERIAL PRIMARY KEY,
    in_game_name    VARCHAR(50) NOT NULL,
    tagline         VARCHAR(15) NOT NULL,
    discord_handle  VARCHAR(50) UNIQUE,
    primary_role    VARCHAR(20) NOT NULL CHECK (primary_role IN ('Vanguard', 'Duelist', 'Strategist')),
    faction_id      INT NOT NULL REFERENCES FACTION(faction_id) ON DELETE RESTRICT,
    CONSTRAINT uq_player_tag UNIQUE (in_game_name, tagline)
);

CREATE TABLE HERO (
    hero_id         SERIAL PRIMARY KEY,
    hero_name       VARCHAR(50) NOT NULL UNIQUE,
    role            VARCHAR(20) NOT NULL CHECK (role IN ('Vanguard', 'Duelist', 'Strategist')),
    attack_type     VARCHAR(20) NOT NULL CHECK (attack_type IN ('Hitscan', 'Projectile', 'Melee'))
);

CREATE TABLE MAP (
    map_id          SERIAL PRIMARY KEY,
    map_name        VARCHAR(80) NOT NULL UNIQUE,
    game_mode       VARCHAR(20) NOT NULL CHECK (game_mode IN ('Domination', 'Convoy', 'Convergence'))
);

CREATE TABLE TOURNAMENT_RULESET (
    ruleset_id          SERIAL PRIMARY KEY,
    format_name         VARCHAR(50) NOT NULL UNIQUE,
    bans_per_team       INT NOT NULL CHECK (bans_per_team >= 0),
    protects_per_team   INT NOT NULL CHECK (protects_per_team >= 0),
    description         TEXT
);

CREATE TABLE SCRIM_SET (
    scrim_id            SERIAL PRIMARY KEY,
    ruleset_id          INT NOT NULL REFERENCES TOURNAMENT_RULESET(ruleset_id) ON DELETE RESTRICT,
    scheduled_date      TIMESTAMP NOT NULL,
    host_faction_id     INT NOT NULL REFERENCES FACTION(faction_id) ON DELETE RESTRICT,
    opponent_faction_id INT NOT NULL REFERENCES FACTION(faction_id) ON DELETE RESTRICT,
    total_games         INT NOT NULL CHECK (total_games >= 1),
    notes               TEXT,
    CONSTRAINT chk_distinct_factions CHECK (host_faction_id <> opponent_faction_id),
    CONSTRAINT uq_scrim_matchup UNIQUE (host_faction_id, opponent_faction_id, scheduled_date)
);

CREATE TABLE MAP_GAME (
    game_id             SERIAL PRIMARY KEY,
    scrim_id            INT NOT NULL REFERENCES SCRIM_SET(scrim_id) ON DELETE CASCADE,
    map_id              INT NOT NULL REFERENCES MAP(map_id) ON DELETE RESTRICT,
    game_number         INT NOT NULL CHECK (game_number >= 1),
    winning_faction_id  INT REFERENCES FACTION(faction_id) ON DELETE RESTRICT,
    duration_seconds    INT CHECK (duration_seconds > 0),
    CONSTRAINT uq_scrim_game_num UNIQUE (scrim_id, game_number)
);

CREATE TABLE MAP_HERO_ACTION (
    action_id       SERIAL PRIMARY KEY,
    game_id         INT NOT NULL REFERENCES MAP_GAME(game_id) ON DELETE CASCADE,
    faction_id      INT NOT NULL REFERENCES FACTION(faction_id) ON DELETE RESTRICT,
    hero_id         INT NOT NULL REFERENCES HERO(hero_id) ON DELETE RESTRICT,
    action_type     VARCHAR(10) NOT NULL CHECK (action_type IN ('BAN', 'PROTECT')),
    action_order    INT NOT NULL CHECK (action_order >= 1),
    CONSTRAINT uq_game_faction_hero UNIQUE (game_id, faction_id, hero_id),
    CONSTRAINT uq_game_faction_order UNIQUE (game_id, faction_id, action_order)
);

CREATE TABLE PLAYER_MAP_PERF (
    perf_id             SERIAL PRIMARY KEY,
    game_id             INT NOT NULL REFERENCES MAP_GAME(game_id) ON DELETE CASCADE,
    player_id           INT NOT NULL REFERENCES PLAYER(player_id) ON DELETE RESTRICT,
    hero_id             INT NOT NULL REFERENCES HERO(hero_id) ON DELETE RESTRICT,
    eliminations        INT NOT NULL DEFAULT 0 CHECK (eliminations >= 0),
    deaths              INT NOT NULL DEFAULT 0 CHECK (deaths >= 0),
    assists             INT NOT NULL DEFAULT 0 CHECK (assists >= 0),
    damage_dealt        INT NOT NULL DEFAULT 0 CHECK (damage_dealt >= 0),
    damage_mitigated    INT NOT NULL DEFAULT 0 CHECK (damage_mitigated >= 0),
    healing_done        INT NOT NULL DEFAULT 0 CHECK (healing_done >= 0),
    object_time_seconds INT NOT NULL DEFAULT 0 CHECK (object_time_seconds >= 0),
    CONSTRAINT uq_game_player UNIQUE (game_id, player_id)
);

CREATE TABLE HERO_SYNERGY (
    synergy_id      SERIAL PRIMARY KEY,
    primary_hero_id INT NOT NULL REFERENCES HERO(hero_id) ON DELETE CASCADE,
    partner_hero_id INT NOT NULL REFERENCES HERO(hero_id) ON DELETE CASCADE,
    synergy_name    VARCHAR(80) NOT NULL,
    description     TEXT,
    CONSTRAINT chk_distinct_synergy_heroes CHECK (primary_hero_id <> partner_hero_id),
    CONSTRAINT uq_hero_synergy_pair UNIQUE (primary_hero_id, partner_hero_id, synergy_name)
);