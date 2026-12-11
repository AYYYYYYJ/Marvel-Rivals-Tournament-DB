# RivalsScrimDB — Marvel Rivals Competitive Scrims & Telemetry

**CS 166: Database Management Systems — Final Project**  
**Institution:** University of California, Riverside  
**Team Members:** Isaiah, Anthony, and Adam  
**Target DBMS:** PostgreSQL + Java JDBC (`EmbeddedSQL`)

---

## 1. Overview & Purpose

**RivalsScrimDB** is a relational database and command-line analytics application built for competitive *Marvel Rivals* teams, coaches, and tournament organizers. Instead of tracking scrimmage results in scattered spreadsheets or Discord logs, the system centralizes roster management, match scheduling, hero draft phases, and per-map player telemetry into a normalized PostgreSQL schema.

### Core Capabilities
* **Roster & Organization Management:** Tracks competitive factions, regional divisions, coaches, and players (uniquely identified by `(in_game_name, tagline)`), enforcing atomic `1:N` total participation so every registered faction has at least one active player.
* **Scrimmage & Draft Integrity:** Schedules best-of-N scrimmage sets under specific tournament rulesets (`TOURNAMENT_RULESET`), enforces distinct competing factions, logs completed map outcomes, and uses `PL/pgSQL` triggers to validate hero bans and protects per map.
* **Competitive Telemetry & Analytics:** Evaluates hero win rates by game mode, Duelist K/D and damage-per-10-minute rankings, unplayed or zero-win heroes, Vanguard damage mitigation efficiency, Strategist out-healing loss discrepancies, and relational division across all game modes.

---

## 2. Repository Structure

```text
Marvel-Rivals-Tournament-DB/
├── README.md                  # Project overview, setup, and usage guide
├── compile.sh                 # Compiles src/EmbeddedSQL.java -> src/bin/EmbeddedSQL.class
├── run.sh                     # Launches the Java JDBC console application
├── lib/
│   └── pg73jdbc3.jar          # PostgreSQL JDBC driver
├── scripts/
│   ├── startPostgreSQL.sh     # Initializes PGDATA/PGSOCKETS and starts PostgreSQL (port 42049)
│   ├── createPostgreDB.sh     # Creates the "Project" database
│   └── stopPostgreDB.sh       # Gracefully stops the PostgreSQL server
├── sql/
│   ├── create_tables.sql      # DDL for all 10 tables, constraints, and PL/pgSQL triggers
│   └── sampleData.sql         # Initial seed data + SERIAL sequence resets
└── src/
    ├── EmbeddedSQL.java       # Main Java JDBC console application (Options 1–16)
    └── bin/                   # Compiled Java bytecode (.class)
```

---

## 3. Database Schema (10 Relations)

| Table | Purpose | Key Constraints & Rules |
| :--- | :--- | :--- |
| `FACTION` | Competing esports teams/organizations | `UNIQUE(team_name)`, `UNIQUE(tag)` |
| `PLAYER` | Competitive roster members | `UNIQUE(in_game_name, tagline)`, role domain check (`Vanguard`, `Duelist`, `Strategist`), `ON DELETE RESTRICT` on faction |
| `HERO` | Playable *Marvel Rivals* hero pool | `UNIQUE(hero_name)`, role domain check |
| `HERO_SYNERGY` | Team-Up passive abilities between hero pairs | Composite PK `(anchor_hero_id, partner_hero_id)`, distinct hero check |
| `MAP` | Competitive map pool & game modes | `UNIQUE(map_name)`, mode check (`Convoy`, `Domination`, `Convergence`) |
| `TOURNAMENT_RULESET` | Draft/ban rulesets (e.g., Standard Draft, Double Ban) | `UNIQUE(format_name)`, non-negative ban/protect limits |
| `SCRIM_SET` | Scheduled or completed best-of-N scrimmage series | `chk_distinct_factions` (`host_faction_id <> opponent_faction_id`), `UNIQUE(host_faction_id, opponent_faction_id, scheduled_date)` |
| `MAP_GAME` | Individual map results within a scrim set | `UNIQUE(scrim_id, game_number)`, `duration_seconds > 0` |
| `MAP_HERO_ACTION` | Per-map hero ban and protect draft log | Enforced via `PL/pgSQL` trigger against `TOURNAMENT_RULESET` limits and duplicate hero picks |
| `PLAYER_MAP_PERF` | Per-player, per-map match statistics | Eliminations, deaths, assists, damage dealt, damage mitigated, healing done |

---

## 4. Getting Started

Run the following commands in order from the `Marvel-Rivals-Tournament-DB` root directory:

```bash
printenv | GREP PG # to find your port number and change port number in the scripts
chmod +x compile.sh run.sh scripts/*.sh
source ./scripts/startPostgreSQL.sh
source ./scripts/createPostgreDB.sh
psql -h localhost -p $PGPORT Project < sql/create_tables.sql
psql -h localhost -p $PGPORT Project < sql/sampleData.sql
./compile.sh
./run.sh
```

> **Important Notes:**
> * **`source` is required:** Running `source ./scripts/startPostgreSQL.sh` exports `PGPORT=YOURPORT#`, `PGDATA`, and `PGSOCKETS` into your active shell session so `psql` and `./run.sh` connect to the right instance.
> * **Fresh initialization:** `startPostgreSQL.sh` resets `/data/backup/$USER` before initializing the cluster. Only run it when setting up PostgreSQL from scratch.

---

## 5. Resetting, Stopping & Restarting the Database

### Reset Tables & Seed Data (Server Already Running)
To wipe all tables and reload the original seed data without restarting PostgreSQL:

```bash
psql -h localhost -p $PGPORT Project < sql/create_tables.sql
psql -h localhost -p $PGPORT Project < sql/sampleData.sql
```

### Stop PostgreSQL Before Logging Off
```bash
source ./scripts/stopPostgreDB.sh
```

### Restart an Existing Database Cluster (Without Wiping Data)
```bash
export PGPORT='YOURPORT#'
pg_ctl -D /data/backup/$USER/myDB/data -o "-c unix_socket_directories=/data/backup/$USER/myDB/sockets -p $PGPORT" start
```

---

## 6. Console Application Menu (`EmbeddedSQL.java`)

### CRUD & Integrity Operations (Options 1–9)
1. **Register New Faction + Initial Captain:** Executes an atomic transaction (`setAutoCommit(false)`) inserting a new `FACTION` and its initial `PLAYER` captain together.
2. **Insert New Player into Faction:** Adds a player to an existing faction using parameterized `PreparedStatement` queries.
3. **Search Players by Name / Role:** Case-insensitive `LIKE` search joined with `FACTION`, with optional role filtering (`Vanguard`, `Duelist`, `Strategist`, or `ALL`).
4. **Update Player Role or Faction Transfer:** Updates a player's primary role and/or transfers them to another faction.
5. **Delete Player, Faction, or Future Scrim:** Deletes a player, deletes a faction (demonstrating `ON DELETE RESTRICT` when active players or scrims exist), or cancels a future `SCRIM_SET` (`scheduled_date > CURRENT_TIMESTAMP`).
6. **Log Map Hero Ban / Protect:** Inserts a draft action into `MAP_HERO_ACTION`, testing `PL/pgSQL` trigger enforcement for draft limits and duplicate bans.
7. **Schedule / Log New Scrim Set:** Creates a `SCRIM_SET` between two distinct factions, automatically reporting whether the series was logged (past timestamp) or scheduled (future timestamp).
8. **View Scrim Sets:** Displays all scrim sets (or filters by Faction ID) with live series scores (`2-1`), derived series winners (`IN PROGRESS`, `TIED`, or winning faction tag), and logged map counts.
9. **Log Completed Map Game (Past Scrim):** Records a completed map result into `MAP_GAME` for a past `SCRIM_SET`, validating series capacity, map ID, and winning faction membership.

### Analytical Reports (Options 10–16)
10. **Query 1 — Head-to-Head Series Summary:** Aggregated map wins and average map duration between any two selected factions.
11. **Query 2 — Hero Win Rate & Avg Output by Game Mode:** Multi-table join and `HAVING` aggregation of win rates, pick counts, average damage, and average healing per game mode.
12. **Query 3 — Top Fragging Duelists:** Subquery ranking Duelists with at least 3 maps played by K/D ratio and normalized damage per 10 minutes.
13. **Query 4 — Unplayed or Zero-Win Heroes:** `LEFT OUTER JOIN` identifying heroes with zero picks or zero recorded wins across all scrims.
14. **Query 5 — Vanguard Anchor Value:** Correlated subquery finding Vanguards whose average damage mitigated exceeds their team's average damage taken across the same matches.
15. **Query 6 — Support Sustain Discrepancy:** Conditional aggregation identifying matches where the losing team's Strategists out-healed the winning team's Strategists.
16. **Query 7 — Factions Competing on ALL Game Modes:** Relational division (`NOT EXISTS ... EXCEPT`) finding factions that have played across every available map game mode.
