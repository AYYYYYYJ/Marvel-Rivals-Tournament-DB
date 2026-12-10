/*
 * RivalsScrimDB Java Console Interface
 * CS 166 - University of California, Riverside
 * Target DBMS: PostgreSQL
 */

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmbeddedSQL {

    private Connection _connection = null;
    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));

    public EmbeddedSQL(String dbname, String dbport, String user, String passwd) throws SQLException {
        System.out.print("Connecting to database...");
        try {
            String url = "jdbc:postgresql://localhost:" + dbport + "/" + dbname;
            System.out.println("Connection URL: " + url + "\n");
            this._connection = DriverManager.getConnection(url, user, passwd);
            System.out.println("Done");
        } catch (Exception e) {
            System.err.println("Error - Unable to Connect to Database: " + e.getMessage());
            System.out.println("Make sure you started postgres on this machine");
            System.exit(-1);
        }
    }

    public int executePreparedQuery(PreparedStatement pstmt) throws SQLException {
            try (ResultSet rs = pstmt.executeQuery()) {
                ResultSetMetaData rsmd = rs.getMetaData();
                int numCol = rsmd.getColumnCount();
    
                String[] headers = new String[numCol];
                int[] widths = new int[numCol];
                for (int i = 0; i < numCol; i++) {
                    headers[i] = rsmd.getColumnLabel(i + 1);
                    widths[i] = headers[i].length();
                }
    
                List<String[]> rows = new ArrayList<>();
                while (rs.next()) {
                    String[] row = new String[numCol];
                    for (int i = 0; i < numCol; i++) {
                        String val = rs.getString(i + 1);
                        if (val == null) {
                            val = "NULL";
                        }
                        row[i] = val;
                        if (val.length() > widths[i]) {
                            widths[i] = val.length();
                        }
                    }
                    rows.add(row);
                }
    
                if (rows.isEmpty()) {
                    System.out.println("(No matching rows found)");
                    return 0;
                }
    
                int totalWidth = 0;
                for (int w : widths) {
                    totalWidth += w + 3;
                }
                String divider = new String(new char[Math.max(0, totalWidth - 3)]).replace('\0', '-');
    
                System.out.println(divider);
                for (int i = 0; i < numCol; i++) {
                    System.out.printf("%-" + (widths[i] + 3) + "s", headers[i]);
                }
                System.out.println();
                System.out.println(divider);
    
                for (String[] row : rows) {
                    for (int i = 0; i < numCol; i++) {
                        System.out.printf("%-" + (widths[i] + 3) + "s", row[i]);
                    }
                    System.out.println();
                }
                System.out.println(divider);
    
                return rows.size();
            }
    }


    
   
    public static void handleSqlError(SQLException ex) {
        String state = ex.getSQLState();
        String message = ex.getMessage();

        String error = message == null ? "" : message.toLowerCase();

        System.err.println("\n[DATABASE ERROR]");

        if ("23503".equals(state) || error.contains("foreign key")) {
            System.err.println("Invalid Foreign Key:");
            System.err.println("The faction ID you entered does not exist.");
            System.err.println("Please choose a faction ID from the database.");

        } else if ("23505".equals(state) || error.contains("unique constraint")) {
            System.err.println("Duplicate Entry:");
            System.err.println("A player or faction with that information already exists.");
            System.err.println("Please use a different name or identifier.");

        } else if ("23514".equals(state) ||
                error.contains("check constraint") ||
                error.contains("violates check")) {

            if (error.contains("primary_role")) {
                System.err.println("Invalid Player Role:");
                System.err.println("The role must be exactly one of:");
                System.err.println("Vanguard, Duelist, or Strategist.");
            } else {
                System.err.println("Invalid Input:");
                System.err.println("One or more values do not meet the database requirements.");
                System.err.println("Please check the allowed values and try again.");
            }

        } else if ("23502".equals(state) || error.contains("not-null constraint")) {
            System.err.println("Missing Required Information:");
            System.err.println("A required field cannot be left empty.");

        } else {
            System.err.println("An unexpected database error occurred.");
            System.err.println("Details: " + message);
        }
    }



    public void cleanup() {
        try {
            if (this._connection != null) {
                this._connection.close();
            }
        } catch (SQLException ignored) {}
    }

    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Usage: java -cp src/bin:lib/pg73jdbc3.jar " + EmbeddedSQL.class.getName() + " <dbname> <port> <user>");
            return;
        }

        Greeting();
        EmbeddedSQL esql = null;
        try {
            Class.forName("org.postgresql.Driver").newInstance();
            String dbname = args[0];
            String dbport = args[1];
            String user = args[2];
            esql = new EmbeddedSQL(dbname, dbport, user, "");

            boolean keepon = true;
            while (keepon) {
                System.out.println("\nMAIN MENU — RivalsScrimDB");
                System.out.println("-------------------------");
                System.out.println("--- CRUD OPERATIONS ---");
                System.out.println(" 1. Register New Faction + Initial Captain ");
                System.out.println(" 2. Insert New Player into Faction");
                System.out.println(" 3. Search Players by Name / Role");
                System.out.println(" 4. Update Player Role or Faction Transfer");
                System.out.println(" 5. Delete Player or Faction");
                System.out.println(" 6. Log Map Hero Ban / Protect");
                System.out.println("--- ANALYTICAL REPORTS ---");
                System.out.println(" 7. Query 1: Head-to-Head Series Summary Between Two Factions");
                System.out.println(" 8. Query 2: Hero Win Rate & Avg Output by Game Mode");
                System.out.println(" 9. Query 3: Top Fragging Duelists by K/D & Dmg/10m");
                System.out.println("10. Query 4: Unplayed or Zero-Win Heroes");
                System.out.println("11. Query 5: Vanguard Anchor Value > Team Avg Damage Taken");
                System.out.println("12. Query 6: Support Sustain Discrepancy (Lost Despite Out-Healing)");
                System.out.println("13. Query 7: Factions Competing on ALL Game Modes");
                System.out.println(" 0. < EXIT");

                switch (readChoice()) {
                    case 1: createFactionWithCaptain(esql); break;
                    case 2: insertPlayer(esql); break;
                    case 3: searchPlayers(esql); break;
                    case 4: updatePlayer(esql); break;
                    case 5: deleteRecord(esql); break;
                    case 6: insertDraftAction(esql); break;
                    case 7: Query1(esql); break;
                    case 8: Query2(esql); break;
                    case 9: Query3(esql); break;
                    case 10: Query4(esql); break;
                    case 11: Query5(esql); break;
                    case 12: Query6(esql); break;
                    case 13: Query7(esql); break;
                    case 0: keepon = false; break;
                    default: System.out.println("Unrecognized choice!"); break;
                }
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        } finally {
            try {
                if (esql != null) {
                    System.out.print("Disconnecting from database...");
                    esql.cleanup();
                    System.out.println("Done\n\nBye !");
                }
            } catch (Exception ignored) {}
        }
    }

    public static void Greeting() {
        System.out.println(
            "\n\n*******************************************************\n" +
            "           RivalsScrimDB User Interface                \n" +
            "*******************************************************\n");
    }

    public static int readChoice() {
        int input;
        do {
            System.out.print("Please make your choice: ");
            try {
                input = Integer.parseInt(in.readLine().trim());
                break;
            } catch (Exception e) {
                System.out.println("Your input is invalid!");
            }
        } while (true);
        return input;
    }

    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(in.readLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid integer. Please try again.");
            }
        }
    }

    public static String readString(String prompt) throws Exception {
        System.out.print(prompt);
        return in.readLine().trim();
    }

    // 1. Atomic Transaction: Faction + Captain (enforces 1:N total participation)
    public static void createFactionWithCaptain(EmbeddedSQL esql) {
        String sqlFaction = "INSERT INTO FACTION (team_name, tag, region, coach_name) VALUES (?, ?, ?, ?) RETURNING faction_id";
        String sqlPlayer = "INSERT INTO PLAYER (in_game_name, tagline, discord_handle, primary_role, faction_id) VALUES (?, ?, ?, ?, ?)";
        try {
            String teamName = readString("\tTeam Name: ");
            String tag = readString("\tTag (e.g., TITAN): ");
            String region = readString("\tRegion (e.g., North America): ");
            String coach = readString("\tCoach Name (optional): ");
            String ign = readString("\tCaptain In-Game Name: ");
            String tagline = readString("\tCaptain Tagline: ");
            String discord = readString("\tCaptain Discord (optional): ");
            String role = readString("\tCaptain Role (Vanguard/Duelist/Strategist): ");

            if (teamName.isEmpty() || ign.isEmpty() || tagline.isEmpty()) {
                System.out.println("Validation Error: Team Name, Captain IGN, and Tagline are required.");
                return;
            }

            esql._connection.setAutoCommit(false);
            try {
                int factionId;
                try (PreparedStatement psF = esql._connection.prepareStatement(sqlFaction)) {
                    psF.setString(1, teamName);
                    psF.setString(2, tag);
                    psF.setString(3, region);
                    psF.setString(4, coach.isEmpty() ? null : coach);
                    try (ResultSet rs = psF.executeQuery()) {
                        rs.next();
                        factionId = rs.getInt(1);
                    }
                }
                try (PreparedStatement psP = esql._connection.prepareStatement(sqlPlayer)) {
                    psP.setString(1, ign);
                    psP.setString(2, tagline);
                    psP.setString(3, discord.isEmpty() ? null : discord);
                    psP.setString(4, role);
                    psP.setInt(5, factionId);
                    psP.executeUpdate();
                }
                esql._connection.commit();
                System.out.println("Transaction Committed! Created Faction ID " + factionId + " with Captain " + ign + ".");
            } catch (SQLException ex) {
                esql._connection.rollback();
                handleSqlError(ex);
            } finally {
                esql._connection.setAutoCommit(true);
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    // 2. Insert Player
    public static void insertPlayer(EmbeddedSQL esql) {
        String sql = "INSERT INTO PLAYER (in_game_name, tagline, discord_handle, primary_role, faction_id) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = esql._connection.prepareStatement(sql)) {
            String ign = readString("\tIn-Game Name: ");
            String tagline = readString("\tTagline: ");
            String discord = readString("\tDiscord Handle (optional): ");
            String role = readString("\tPrimary Role (Vanguard/Duelist/Strategist): ");
            int factionId = readInt("\tFaction ID: ");

            if (ign.isEmpty() || tagline.isEmpty()) {
                System.out.println("Validation Error: IGN and Tagline cannot be empty.");
                return;
            }

            pstmt.setString(1, ign);
            pstmt.setString(2, tagline);
            pstmt.setString(3, discord.isEmpty() ? null : discord);
            pstmt.setString(4, role);
            pstmt.setInt(5, factionId);
            pstmt.executeUpdate();
            System.out.println("Player inserted successfully!");
        } catch (SQLException ex) {
            handleSqlError(ex);
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    // 3. Search Players across PLAYER and FACTION
    public static void searchPlayers(EmbeddedSQL esql) {
        try {
            String nameFilter = readString("\tEnter IGN search filter (leave blank for all): ");
            String roleFilter = readString("\tEnter Role filter (Vanguard/Duelist/Strategist or ALL): ").toUpperCase();

            String sql = "SELECT p.player_id, p.in_game_name, p.tagline, p.primary_role, f.faction_id, f.team_name, f.tag " +
                         "FROM PLAYER p JOIN FACTION f ON p.faction_id = f.faction_id " +
                         "WHERE LOWER(p.in_game_name) LIKE LOWER(?) " +
                         (roleFilter.equals("ALL") || roleFilter.isEmpty() ? "" : "AND UPPER(p.primary_role) = ? ") +
                         "ORDER BY f.team_name, p.in_game_name";

            try (PreparedStatement pstmt = esql._connection.prepareStatement(sql)) {
                pstmt.setString(1, "%" + nameFilter + "%");
                if (!roleFilter.equals("ALL") && !roleFilter.isEmpty()) {
                    pstmt.setString(2, roleFilter);
                }
                int rowCount = esql.executePreparedQuery(pstmt);
                System.out.println("total row(s): " + rowCount);
            }
        } catch (SQLException ex) {
            handleSqlError(ex);
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

// 4. Update Player
    public static void updatePlayer(EmbeddedSQL esql) {
        String selectSql = "SELECT player_id, in_game_name, primary_role, faction_id " + "FROM PLAYER ORDER BY player_id";

        try (PreparedStatement selectStmt = esql._connection.prepareStatement(selectSql);
            ResultSet rs = selectStmt.executeQuery()) {

            System.out.println("\n--- UPDATE PLAYER ---");
            System.out.println("Available Players:\n");
            // formatting
            System.out.printf("%-8s %-25s %-15s %-12s%n",
                            "ID", "Player Name", "Current Role", "Faction ID");
            System.out.println("------------------------------------------------------------");

            while (rs.next()) {
            // extra formatting
                System.out.printf("%-8d %-25s %-15s %-12d%n",
                    rs.getInt("player_id"),
                    rs.getString("in_game_name"),
                    rs.getString("primary_role"),
                    rs.getInt("faction_id"));
            }

        } catch (SQLException ex) {
            handleSqlError(ex);
            return;
        }

        try {
            int playerId = readInt("\nEnter Player ID to update: ");

            // Retrieve and display the selected player's current information.
            String playerSql = "SELECT primary_role, faction_id FROM PLAYER WHERE player_id = ?";

            String currentRole;
            int currentFactionId;

            try (PreparedStatement playerStmt = esql._connection.prepareStatement(playerSql)) {

                playerStmt.setInt(1, playerId);

                try (ResultSet rs = playerStmt.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("No player found with ID " + playerId);
                        return;
                    }

                    currentRole = rs.getString("primary_role");
                    currentFactionId = rs.getInt("faction_id");
                }
            }

            System.out.println("\nCurrent Role: " + currentRole);
            System.out.println("Current Faction ID: " + currentFactionId);

            // ask for the updated information
            String newRole = readString("\nEnter New Role (Vanguard/Duelist/Strategist): ");

            int newFactionId = readInt("Enter New Faction ID: ");
            System.out.println();

            String updateSql = "UPDATE PLAYER SET primary_role = ?, faction_id = ? WHERE player_id = ?";

            try (PreparedStatement updateStmt = esql._connection.prepareStatement(updateSql)) {

                updateStmt.setString(1, newRole);
                updateStmt.setInt(2, newFactionId);
                updateStmt.setInt(3, playerId);

                int rows = updateStmt.executeUpdate();

                System.out.println(rows > 0 ? "Player updated successfully!" : "No player found with ID " + playerId);
            }

        } catch (SQLException ex) {
            handleSqlError(ex);
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }


    
    // 5. Delete Record
    public static void deleteRecord(EmbeddedSQL esql) {
        try {
            int choice = readInt("\tDelete (1) Player or (2) Faction? ");

            if (choice == 1) {
                // Display all players.
                String selectSql = "SELECT player_id, in_game_name, primary_role, faction_id FROM PLAYER ORDER BY player_id";

                try (PreparedStatement selectStmt = esql._connection.prepareStatement(selectSql);
                    ResultSet rs = selectStmt.executeQuery()) {

                    System.out.println("\n--- AVAILABLE PLAYERS ---");
                    //formatting
                    System.out.printf("%-8s %-25s %-15s %-12s%n",
                        "ID", "Player Name", "Role", "Faction ID");
                    System.out.println("------------------------------------------------------------");

                    while (rs.next()) {
                        System.out.printf("%-8d %-25s %-15s %-12d%n",
                            rs.getInt("player_id"),
                            rs.getString("in_game_name"),
                            rs.getString("primary_role"),
                            rs.getInt("faction_id"));
                    }
                }

            } else if (choice == 2) {
                // Display all factions.
                String selectSql = "SELECT faction_id, team_name FROM FACTION ORDER BY faction_id";

                try (PreparedStatement selectStmt = esql._connection.prepareStatement(selectSql);
                    ResultSet rs = selectStmt.executeQuery()) {

                    System.out.println("\n--- AVAILABLE FACTIONS ---");
                    //formatting
                    System.out.printf("%-12s %-30s%n", "Faction ID", "Team Name");
                    System.out.println("------------------------------------------");

                    while (rs.next()) {
                        System.out.printf("%-12d %-30s%n",
                            rs.getInt("faction_id"),
                            rs.getString("team_name"));
                    }
                }

            } else {
                System.out.println("Invalid choice. Please select 1 or 2.");
                return;
            }

            // Ask for the ID after displaying the appropriate list.
            int id = readInt("\nEnter Target ID to delete: ");

            String sql = (choice == 1) ? "DELETE FROM PLAYER WHERE player_id = ?" : "DELETE FROM FACTION WHERE faction_id = ?";

            try (PreparedStatement pstmt = esql._connection.prepareStatement(sql)) {

                pstmt.setInt(1, id);
                int rows = pstmt.executeUpdate();

                System.out.println(rows > 0 ? "Record deleted successfully." : "Record ID not found.");
            }

        } catch (SQLException ex) {
            handleSqlError(ex);
        }
    }


    
    
    // 6. Insert Map Hero Ban/Protect (Tests PL/pgSQL Trigger)
    public static void insertDraftAction(EmbeddedSQL esql) {
        try {
            // display available games and their draft formats.
            String gameSql = "SELECT mg.game_id, mg.scrim_id, mg.game_number, mg.map_id, tr.format_name, tr.bans_per_team, tr.protects_per_team FROM MAP_GAME mg JOIN SCRIM_SET ss ON mg.scrim_id = ss.scrim_id JOIN TOURNAMENT_RULESET tr ON ss.ruleset_id = tr.ruleset_id ORDER BY mg.game_id";

            try (PreparedStatement stmt = esql._connection.prepareStatement(gameSql); ResultSet rs = stmt.executeQuery()) {
                System.out.println("\n--- AVAILABLE GAMES ---");
                System.out.printf("%-8s %-8s %-10s %-8s %-20s %-8s %-12s%n", "Game ID", "Scrim", "Game No.", "Map ID", "Draft Format", "Max BAN", "Max PROTECT");

                while (rs.next()) {
                    System.out.printf("%-8d %-8d %-10d %-8d %-20s %-8d %-12d%n", rs.getInt("game_id"), rs.getInt("scrim_id"), rs.getInt("game_number"), rs.getInt("map_id"), rs.getString("format_name"), rs.getInt("bans_per_team"), rs.getInt("protects_per_team"));
                }
            }

            // display available factions.
            String factionSql = "SELECT faction_id, team_name FROM FACTION ORDER BY faction_id";

            try (PreparedStatement stmt = esql._connection.prepareStatement(factionSql); ResultSet rs = stmt.executeQuery()) {
                System.out.println("\n--- AVAILABLE FACTIONS ---");
                System.out.printf("%-12s %-30s%n", "Faction ID", "Team Name");

                while (rs.next()) {
                    System.out.printf("%-12d %-30s%n", rs.getInt("faction_id"), rs.getString("team_name"));
                }
            }

            // display available heroes.
            String heroSql = "SELECT hero_id, hero_name, role FROM HERO ORDER BY hero_id";

            try (PreparedStatement stmt = esql._connection.prepareStatement(heroSql); ResultSet rs = stmt.executeQuery()) {
                System.out.println("\n--- AVAILABLE HEROES ---");
                System.out.printf("%-10s %-25s %-15s%n", "Hero ID", "Hero Name", "Role");

                while (rs.next()) {
                    System.out.printf("%-10d %-25s %-15s%n", rs.getInt("hero_id"), rs.getString("hero_name"), rs.getString("role"));
                }
            }

            int gameId = readInt("\n\tGame ID: ");

            // retrieve the selected game's draft rules.
            String rulesSql = "SELECT tr.format_name, tr.bans_per_team, tr.protects_per_team FROM MAP_GAME mg JOIN SCRIM_SET ss ON mg.scrim_id = ss.scrim_id JOIN TOURNAMENT_RULESET tr ON ss.ruleset_id = tr.ruleset_id WHERE mg.game_id = ?";

            int maxBans;
            int maxProtects;

            try (PreparedStatement stmt = esql._connection.prepareStatement(rulesSql)) {
                stmt.setInt(1, gameId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Game ID not found.");
                        return;
                    }

                    maxBans = rs.getInt("bans_per_team");
                    maxProtects = rs.getInt("protects_per_team");

                    System.out.println("\n--- SELECTED GAME ---");
                    System.out.println("Game ID: " + gameId);
                    System.out.println("Draft Format: " + rs.getString("format_name"));
                    System.out.println("Bans allowed per team: " + maxBans);
                    System.out.println("Protects allowed per team: " + maxProtects);
                }
            }

            int factionId = readInt("\n\tFaction ID: ");

            // retrieve the selected faction's current draft usage.
            String countSql = "SELECT action_type, COUNT(*) AS total FROM MAP_HERO_ACTION WHERE game_id = ? AND faction_id = ? GROUP BY action_type";

            int bansUsed = 0;
            int protectsUsed = 0;

            try (PreparedStatement stmt = esql._connection.prepareStatement(countSql)) {
                stmt.setInt(1, gameId);
                stmt.setInt(2, factionId);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        if ("BAN".equalsIgnoreCase(rs.getString("action_type"))) bansUsed = rs.getInt("total");
                        if ("PROTECT".equalsIgnoreCase(rs.getString("action_type"))) protectsUsed = rs.getInt("total");
                    }
                }
            }

            int bansRemaining = maxBans - bansUsed;
            int protectsRemaining = maxProtects - protectsUsed;

            System.out.println("\n--- FACTION DRAFT STATUS ---");
            System.out.println("BANs used: " + bansUsed + " / " + maxBans);
            System.out.println("BANs remaining: " + bansRemaining);
            System.out.println("PROTECTs used: " + protectsUsed + " / " + maxProtects);
            System.out.println("PROTECTs remaining: " + protectsRemaining);

            System.out.println("\nYou can still:");
            if (bansRemaining > 0) System.out.println("- BAN " + bansRemaining + " more hero(es)");
            if (protectsRemaining > 0) System.out.println("- PROTECT " + protectsRemaining + " more hero(es)");
            if (bansRemaining <= 0 && protectsRemaining <= 0) System.out.println("- No more draft actions are available.");

            // Collect and insert the draft action.
            int heroId = readInt("\n\tHero ID: ");
            String type = readString("\tAction Type (BAN/PROTECT): ").trim().toUpperCase();
            int order = readInt("\tAction Order (1, 2, ...): ");

            if (!type.equals("BAN") && !type.equals("PROTECT")) {
                System.out.println("Invalid action type. Enter BAN or PROTECT.");
                return;
            }

            if (type.equals("BAN") && bansRemaining <= 0) {
                System.out.println("BAN limit reached. This faction cannot ban another hero.");
                return;
            }

            if (type.equals("PROTECT") && protectsRemaining <= 0) {
                System.out.println("PROTECT limit reached. This faction cannot protect another hero.");
                return;
            }

            String insertSql = "INSERT INTO MAP_HERO_ACTION (game_id, faction_id, hero_id, action_type, action_order) VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement pstmt = esql._connection.prepareStatement(insertSql)) {
                pstmt.setInt(1, gameId);
                pstmt.setInt(2, factionId);
                pstmt.setInt(3, heroId);
                pstmt.setString(4, type);
                pstmt.setInt(5, order);
                pstmt.executeUpdate();
                System.out.println("\nDraft action recorded successfully!");
            }

        } catch (SQLException ex) {
            handleSqlError(ex);
        } catch (Exception e) {
            System.err.println("Unable to record draft action: " + e.getMessage());
        }
    }



    // Query 1: Calculate the overall map win/loss record and average game 
    // duration between two specified factions across all scrimmage sets (Aggregation + Joins)
    public static void Query1(EmbeddedSQL esql) {
        String sql = "SELECT f1.team_name AS faction_1, f2.team_name AS faction_2, " +
                     "COUNT(mg.game_id) AS total_maps, " +
                     "SUM(CASE WHEN mg.winning_faction_id = f1.faction_id THEN 1 ELSE 0 END) AS faction_1_wins, " +
                     "SUM(CASE WHEN mg.winning_faction_id = f2.faction_id THEN 1 ELSE 0 END) AS faction_2_wins, " +
                     "ROUND(AVG(mg.duration_seconds), 1) AS avg_duration_sec " +
                     "FROM SCRIM_SET ss " +
                     "JOIN MAP_GAME mg ON ss.scrim_id = mg.scrim_id " +
                     "JOIN FACTION f1 ON f1.faction_id = ? " +
                     "JOIN FACTION f2 ON f2.faction_id = ? " +
                     "WHERE ((ss.host_faction_id = f1.faction_id AND ss.opponent_faction_id = f2.faction_id) " +
                     "    OR (ss.host_faction_id = f2.faction_id AND ss.opponent_faction_id = f1.faction_id)) " +
                     "  AND mg.winning_faction_id IS NOT NULL " +
                     "GROUP BY f1.team_name, f2.team_name";
        try (PreparedStatement pstmt = esql._connection.prepareStatement(sql)) {
            int f1 = readInt("\tEnter First Faction ID: ");
            int f2 = readInt("\tEnter Second Faction ID: ");
            pstmt.setInt(1, f1);
            pstmt.setInt(2, f2);
            System.out.println("total row(s): " + esql.executePreparedQuery(pstmt));
        } catch (SQLException ex) {
            handleSqlError(ex);
        }
    }

    // Query 2: Identify win rate, total picks, and average damage/healing 
    // for each HERO grouped by MAP.game_mode (Multi-Table Join + Aggregation)
    public static void Query2(EmbeddedSQL esql) {
        String sql = "SELECT h.hero_name, h.role, m.game_mode, COUNT(*) AS total_picks, " +
                     "ROUND(100.0 * SUM(CASE WHEN p.faction_id = mg.winning_faction_id THEN 1 ELSE 0 END) / COUNT(*), 1) AS win_rate_pct, " +
                     "ROUND(AVG(pmp.damage_dealt), 0) AS avg_damage, " +
                     "ROUND(AVG(pmp.healing_done), 0) AS avg_healing " +
                     "FROM PLAYER_MAP_PERF pmp " +
                     "JOIN HERO h ON pmp.hero_id = h.hero_id " +
                     "JOIN PLAYER p ON pmp.player_id = p.player_id " +
                     "JOIN MAP_GAME mg ON pmp.game_id = mg.game_id " +
                     "JOIN MAP m ON mg.map_id = m.map_id " +
                     "WHERE mg.winning_faction_id IS NOT NULL " +
                     "GROUP BY h.hero_name, h.role, m.game_mode " +
                     "HAVING COUNT(*) >= 5 " +
                     "ORDER BY win_rate_pct DESC, total_picks DESC";
        try (PreparedStatement pstmt = esql._connection.prepareStatement(sql)) {
            System.out.println("total row(s): " + esql.executePreparedQuery(pstmt));
        } catch (SQLException ex) {
            handleSqlError(ex);
        }
    }

    // Query 3: Rank players in the Duelist role based on K/D ratio and average
    // damage per 10 minutes with at least 3 maps played (Subquery + Grouping + Ranking)
    public static void Query3(EmbeddedSQL esql) {
        String sql = "SELECT stats.in_game_name, stats.team, stats.maps_played, stats.kd_ratio, stats.dmg_per_10m " +
                     "FROM ( " +
                     "    SELECT p.player_id, p.in_game_name, f.tag AS team, " +
                     "           COUNT(pmp.game_id) AS maps_played, " +
                     "           ROUND(SUM(pmp.eliminations)::NUMERIC / GREATEST(SUM(pmp.deaths), 1), 2) AS kd_ratio, " +
                     "           ROUND(AVG(pmp.damage_dealt * 600.0 / mg.duration_seconds), 0) AS dmg_per_10m " +
                     "    FROM PLAYER p " +
                     "    JOIN FACTION f ON p.faction_id = f.faction_id " +
                     "    JOIN PLAYER_MAP_PERF pmp ON p.player_id = pmp.player_id " +
                     "    JOIN MAP_GAME mg ON pmp.game_id = mg.game_id " +
                     "    WHERE p.primary_role = 'Duelist' " +
                     "    GROUP BY p.player_id, p.in_game_name, f.tag " +
                     "    HAVING COUNT(pmp.game_id) >= 3 " +
                     ") stats " +
                     "ORDER BY stats.kd_ratio DESC, stats.dmg_per_10m DESC";
        try (PreparedStatement pstmt = esql._connection.prepareStatement(sql)) {
            System.out.println("total row(s): " + esql.executePreparedQuery(pstmt));
        } catch (SQLException ex) {
            handleSqlError(ex);
        }
    }

    // Query 4: Identify all heroes in HERO that have never been picked in a 
    // scrim OR have zero recorded wins across all logged matches (Left Outer Join)
    public static void Query4(EmbeddedSQL esql) {
        String sql = "SELECT h.hero_id, h.hero_name, h.role, " +
                     "COUNT(pmp.perf_id) AS total_picks, " +
                     "COALESCE(SUM(CASE WHEN p.faction_id = mg.winning_faction_id THEN 1 ELSE 0 END), 0) AS total_wins " +
                     "FROM HERO h " +
                     "LEFT JOIN PLAYER_MAP_PERF pmp ON h.hero_id = pmp.hero_id " +
                     "LEFT JOIN PLAYER p ON pmp.player_id = p.player_id " +
                     "LEFT JOIN MAP_GAME mg ON pmp.game_id = mg.game_id " +
                     "GROUP BY h.hero_id, h.hero_name, h.role " +
                     "HAVING COUNT(pmp.perf_id) = 0 " +
                     "    OR COALESCE(SUM(CASE WHEN p.faction_id = mg.winning_faction_id THEN 1 ELSE 0 END), 0) = 0 " +
                     "ORDER BY total_picks ASC, h.hero_name";
        try (PreparedStatement pstmt = esql._connection.prepareStatement(sql)) {
            System.out.println("total row(s): " + esql.executePreparedQuery(pstmt));
        } catch (SQLException ex) {
            handleSqlError(ex);
        }
    }

    // Query 5: Find Vanguard players whose average damage_mitigated per match 
    // exceeds their team's average damage taken across the same set of games 
    // (Correlated Subquery)
    public static void Query5(EmbeddedSQL esql) {
        String sql = "SELECT p.in_game_name, f.team_name, COUNT(pmp.game_id) AS games_played, " +
                     "ROUND(AVG(pmp.damage_mitigated), 0) AS avg_damage_mitigated " +
                     "FROM PLAYER p " +
                     "JOIN FACTION f ON p.faction_id = f.faction_id " +
                     "JOIN PLAYER_MAP_PERF pmp ON p.player_id = pmp.player_id " +
                     "WHERE p.primary_role = 'Vanguard' " +
                     "GROUP BY p.player_id, p.in_game_name, f.faction_id, f.team_name " +
                     "HAVING AVG(pmp.damage_mitigated) > ( " +
                     "    SELECT AVG(opp_perf.damage_dealt) " +
                     "    FROM PLAYER_MAP_PERF opp_perf " +
                     "    JOIN PLAYER opp_p ON opp_perf.player_id = opp_p.player_id " +
                     "    WHERE opp_p.faction_id <> f.faction_id " +
                     "      AND opp_perf.game_id IN ( " +
                     "          SELECT pmp_sub.game_id FROM PLAYER_MAP_PERF pmp_sub WHERE pmp_sub.player_id = p.player_id " +
                     "      ) " +
                     ") " +
                     "ORDER BY avg_damage_mitigated DESC";
        try (PreparedStatement pstmt = esql._connection.prepareStatement(sql)) {
            System.out.println("total row(s): " + esql.executePreparedQuery(pstmt));
        } catch (SQLException ex) {
            handleSqlError(ex);
        }
    }

    // Query 6: Retrieve games where a faction lost despite its Strategist 
    // players out-healing the opposing faction's Strategist players 
    // (Set Comparison + Conditional Aggregation)
    public static void Query6(EmbeddedSQL esql) {
        String sql = "SELECT mg.game_id, m.map_name, loser.team_name AS losing_team, winner.team_name AS winning_team, " +
                     "SUM(CASE WHEN p.faction_id <> mg.winning_faction_id THEN pmp.healing_done ELSE 0 END) AS loser_strategist_heal, " +
                     "SUM(CASE WHEN p.faction_id = mg.winning_faction_id THEN pmp.healing_done ELSE 0 END) AS winner_strategist_heal " +
                     "FROM MAP_GAME mg " +
                     "JOIN SCRIM_SET ss ON mg.scrim_id = ss.scrim_id " +
                     "JOIN MAP m ON mg.map_id = m.map_id " +
                     "JOIN PLAYER_MAP_PERF pmp ON mg.game_id = pmp.game_id " +
                     "JOIN PLAYER p ON pmp.player_id = p.player_id " +
                     "JOIN HERO h ON pmp.hero_id = h.hero_id " +
                     "JOIN FACTION winner ON mg.winning_faction_id = winner.faction_id " +
                     "JOIN FACTION loser ON loser.faction_id = (CASE WHEN ss.host_faction_id = mg.winning_faction_id THEN ss.opponent_faction_id ELSE ss.host_faction_id END) " +
                     "WHERE mg.winning_faction_id IS NOT NULL " +
                     "  AND h.role = 'Strategist' " +
                     "GROUP BY mg.game_id, m.map_name, loser.team_name, winner.team_name " +
                     "HAVING SUM(CASE WHEN p.faction_id <> mg.winning_faction_id THEN pmp.healing_done ELSE 0 END) > " +
                     "       SUM(CASE WHEN p.faction_id = mg.winning_faction_id THEN pmp.healing_done ELSE 0 END)";
        try (PreparedStatement pstmt = esql._connection.prepareStatement(sql)) {
            System.out.println("total row(s): " + esql.executePreparedQuery(pstmt));
        } catch (SQLException ex) {
            handleSqlError(ex);
        }
    }

    // Query 7: Find factions that have competed across every available map 
    // game mode (Universal Condition / Relational Division)
    public static void Query7(EmbeddedSQL esql) {
        String sql = "SELECT f.faction_id, f.team_name, f.tag FROM FACTION f WHERE NOT EXISTS (" +
                     "SELECT DISTINCT m.game_mode FROM MAP m EXCEPT SELECT DISTINCT m2.game_mode " +
                     "FROM MAP_GAME mg JOIN MAP m2 ON mg.map_id = m2.map_id JOIN SCRIM_SET ss ON mg.scrim_id = ss.scrim_id " +
                     "WHERE ss.host_faction_id = f.faction_id OR ss.opponent_faction_id = f.faction_id)";
        try (PreparedStatement pstmt = esql._connection.prepareStatement(sql)) {
            System.out.println("total row(s): " + esql.executePreparedQuery(pstmt));
        } catch (SQLException ex) {
            handleSqlError(ex);
        }
    }
} // end class EmbeddedSQL