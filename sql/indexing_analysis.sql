--index 1 is meant to help with query 5 using the player_id and game_id columns, and reduce the need for sequential scans.
create index Player_Map_PERF_idx on PLAYER_MAP_PERF(player_id, game_id);
--index 2 is meant to help with query 6's where filter using the role column.
create index hero_idx on Hero(role);
