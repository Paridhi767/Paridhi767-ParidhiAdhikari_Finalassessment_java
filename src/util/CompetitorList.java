package util;

import db.DBConnection;
import model.PACompetitor;

import java.sql.*;
import java.util.*;

/**
 * CompetitorList class that manages a list of competitors and generates reports.
 * 
 * <p>This class provides methods to retrieve competitor data from the CompetitionDB
 * MySQL database, generate full and short details for individual competitors,
 * print all competitor details, and produce statistical summaries including
 * score frequencies.</p>
 * 
 * <p>The class connects to the database using {@link db.DBConnection} and retrieves
 * data from the Users and CompetitorScores tables.</p>
 * 
 * <h2>Overall Score Calculation</h2>
 * <p>Overall scores are calculated using a weighted average method where later 
 * rounds carry more weight to reward improvement:</p>
 * <ul>
 *   <li>Round 1: Weight = 1</li>
 *   <li>Round 2: Weight = 2</li>
 *   <li>Round 3: Weight = 3</li>
 *   <li>Round 4: Weight = 4</li>
 *   <li>Round 5: Weight = 5</li>
 * </ul>
 * <p>Formula: (Score1×1 + Score2×2 + Score3×3 + Score4×4 + Score5×5) / (1+2+3+4+5)</p>
 * 
 * <h2>Usage Example</h2>
 * <pre>
 *     // Get a single competitor
 *     PACompetitor comp = CompetitorList.getCompetitor(2);
 *     
 *     // Print full details to console
 *     CompetitorList.printFullDetails(2);
 *     
 *     // Print short details to console
 *     CompetitorList.printShortDetails(2);
 *     
 *     // Print statistical summary
 *     CompetitorList.printStatisticalSummary();
 * </pre>
 * 
 * @author PA
 * @version 1.0
 * @see model.PACompetitor
 * @see db.DBConnection
 */
public class CompetitorList {

    /**
     * Retrieves a PACompetitor object from the database by competitor ID.
     * 
     * <p>Queries the Users table joined with CompetitorScores to build a complete
     * competitor object with all scores loaded.</p>
     * 
     * @param competitorID the unique ID of the competitor to retrieve
     * @return PACompetitor object if found, null if not found or on error
     */
    public static PACompetitor getCompetitor(int competitorID) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT u.userID, u.firstName, u.lastName, u.email, u.password, u.level, " +
                         "cs.score1, cs.score2, cs.score3, cs.score4, cs.score5, cs.roundsPlayed " +
                         "FROM Users u " +
                         "LEFT JOIN CompetitorScores cs ON u.userID = cs.competitorID " +
                         "WHERE u.userID = ? AND u.role = 'Player'";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, competitorID);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) return null;

            PACompetitor comp = new PACompetitor(
                rs.getInt("userID"),
                rs.getString("firstName"),
                rs.getString("lastName"),
                rs.getString("email"),
                rs.getString("password"),
                rs.getString("level")
            );

            int rounds = rs.getInt("roundsPlayed");
            if (rounds > 0) {
                comp.setScores(
                    rs.getObject("score1") != null ? rs.getInt("score1") : 0,
                    rs.getObject("score2") != null ? rs.getInt("score2") : 0,
                    rs.getObject("score3") != null ? rs.getInt("score3") : 0,
                    rs.getObject("score4") != null ? rs.getInt("score4") : 0,
                    rs.getObject("score5") != null ? rs.getInt("score5") : 0,
                    rounds
                );
            }
            return comp;

        } catch (SQLException e) {
            System.err.println("Error retrieving competitor: " + e.getMessage());
            return null;
        }
    }

    /**
     * Retrieves all competitors from the database.
     * 
     * <p>Queries all users with role 'Player' and builds PACompetitor objects
     * for each one, including their scores from CompetitorScores table.</p>
     * 
     * @return ArrayList of all PACompetitor objects, empty list if none found
     */
    public static ArrayList<PACompetitor> getAllCompetitors() {
        ArrayList<PACompetitor> competitors = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT userID FROM Users WHERE role = 'Player' ORDER BY userID";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                PACompetitor comp = getCompetitor(rs.getInt("userID"));
                if (comp != null) competitors.add(comp);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all competitors: " + e.getMessage());
        }
        return competitors;
    }

    /**
     * Prints full details for a specific competitor to the console.
     * 
     * <p>Output format:</p>
     * <pre>
     * Full Details for CompetitorID 200:
     * CompetitorID 200, name Alice Green. Alice is a Beginner and received these scores: 4, 3, 5, 2, 4.
     * This gives them an overall score of 3.6.
     * </pre>
     * 
     * @param competitorID the unique ID of the competitor
     */
    public static void printFullDetails(int competitorID) {
        PACompetitor comp = getCompetitor(competitorID);
        if (comp == null) {
            System.out.println("Competitor with ID " + competitorID + " not found.");
            return;
        }
        System.out.println("Full Details for CompetitorID " + competitorID + ":");
        System.out.println(comp.getFullDetails());
    }

    /**
     * Prints short details for a specific competitor to the console.
     * 
     * <p>Output format:</p>
     * <pre>
     * Short Details for CompetitorID 202:
     * CN 202 (CW) has overall score 4.6.
     * </pre>
     * 
     * @param competitorID the unique ID of the competitor
     */
    public static void printShortDetails(int competitorID) {
        PACompetitor comp = getCompetitor(competitorID);
        if (comp == null) {
            System.out.println("Competitor with ID " + competitorID + " not found.");
            return;
        }
        System.out.println("Short Details for CompetitorID " + competitorID + ":");
        System.out.println(comp.getShortDetails());
    }

    /**
     * Prints full and short details for all competitors in the database.
     * 
     * <p>Iterates through all competitors and prints both full and short
     * details for each one, separated by divider lines.</p>
     */
    public static void printAllCompetitorDetails() {
        ArrayList<PACompetitor> competitors = getAllCompetitors();
        System.out.println("\n========== ALL COMPETITOR DETAILS ==========\n");

        for (PACompetitor comp : competitors) {
            System.out.println("Full Details for CompetitorID " + comp.getCompetitorID() + ":");
            System.out.println(comp.getFullDetails());
            System.out.println();
            System.out.println("Short Details for CompetitorID " + comp.getCompetitorID() + ":");
            System.out.println(comp.getShortDetails());
            System.out.println("\n--------------------------------------------\n");
        }
    }

    /**
     * Prints statistical summary to the console including:
     * <ul>
     *   <li>Total number of competitors</li>
     *   <li>Competitor with the highest weighted average score</li>
     *   <li>Frequency table of individual scores</li>
     * </ul>
     * 
     * <p>Example output:</p>
     * <pre>
     * ========== STATISTICAL SUMMARY ==========
     * 
     * Total number of competitors: 4
     * Competitor with the highest score: Carol White with an overall score of 4.6
     * Frequency of individual scores:
     * Score:     2   3   4   5
     * Frequency: 1   6   10  7
     * 
     * ==========================================
     * </pre>
     */
    public static void printStatisticalSummary() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("\n STATISTICAL SUMMARY \n");

            // Total number of competitors
            String countSql = "SELECT COUNT(DISTINCT userID) as total FROM Users WHERE role = 'Player'";
            Statement countStmt = conn.createStatement();
            ResultSet countRs = countStmt.executeQuery(countSql);
            countRs.next();
            int totalCompetitors = countRs.getInt("total");
            System.out.println("Total number of competitors: " + totalCompetitors);

            // Competitor with highest overall score (weighted average)
            ArrayList<PACompetitor> all = getAllCompetitors();
            PACompetitor highest = null;
            for (PACompetitor comp : all) {
                if (highest == null || comp.getOverallScore() > highest.getOverallScore()) {
                    highest = comp;
                }
            }
            if (highest != null) {
                System.out.println("Competitor with the highest score: " + 
                    highest.getName().getFullName() + " with an overall score of " + 
                    highest.getOverallScore());
            }

            // Frequency of individual scores
            String freqSql = "SELECT score, COUNT(*) as frequency FROM (" +
                             "SELECT score1 as score FROM CompetitorScores WHERE score1 IS NOT NULL " +
                             "UNION ALL SELECT score2 FROM CompetitorScores WHERE score2 IS NOT NULL " +
                             "UNION ALL SELECT score3 FROM CompetitorScores WHERE score3 IS NOT NULL " +
                             "UNION ALL SELECT score4 FROM CompetitorScores WHERE score4 IS NOT NULL " +
                             "UNION ALL SELECT score5 FROM CompetitorScores WHERE score5 IS NOT NULL" +
                             ") AS allScores GROUP BY score ORDER BY score";
            Statement freqStmt = conn.createStatement();
            ResultSet freqRs = freqStmt.executeQuery(freqSql);

            Map<Integer, Integer> scoreFrequency = new TreeMap<>();
            while (freqRs.next()) {
                scoreFrequency.put(freqRs.getInt("score"), freqRs.getInt("frequency"));
            }

            if (!scoreFrequency.isEmpty()) {
                System.out.println("Frequency of individual scores:");
                StringBuilder scores = new StringBuilder("Score:     ");
                StringBuilder frequencies = new StringBuilder("Frequency: ");

                for (Map.Entry<Integer, Integer> entry : scoreFrequency.entrySet()) {
                    scores.append(String.format("%-4d", entry.getKey()));
                    frequencies.append(String.format("%-4d", entry.getValue()));
                }
                System.out.println(scores.toString());
                System.out.println(frequencies.toString());
            }

            System.out.println("\n \n");

        } catch (SQLException e) {
            System.err.println("Error generating statistical summary: " + e.getMessage());
        }
    }

    /**
     * Returns statistical summary as a formatted string for GUI display.
     * 
     * <p>Generates the same information as {@link #printStatisticalSummary()}
     * but returns it as a String instead of printing to console.</p>
     * 
     * @return formatted statistical summary string
     */
    public static String getStatisticalSummaryText() {
        StringBuilder sb = new StringBuilder();
        try (Connection conn = DBConnection.getConnection()) {
            String countSql = "SELECT COUNT(DISTINCT userID) as total FROM Users WHERE role = 'Player'";
            Statement countStmt = conn.createStatement();
            ResultSet countRs = countStmt.executeQuery(countSql);
            countRs.next();
            sb.append("Statistical Summary:\n\n");
            sb.append("• Total number of competitors: ").append(countRs.getInt("total")).append("\n\n");

            ArrayList<PACompetitor> all = getAllCompetitors();
            PACompetitor highest = null;
            for (PACompetitor comp : all) {
                if (highest == null || comp.getOverallScore() > highest.getOverallScore()) {
                    highest = comp;
                }
            }
            if (highest != null) {
                sb.append("• Competitor with the highest score: ")
                  .append(highest.getName().getFullName())
                  .append(" with an overall score of ").append(highest.getOverallScore()).append("\n\n");
            }

            String freqSql = "SELECT score, COUNT(*) as frequency FROM (" +
                             "SELECT score1 as score FROM CompetitorScores WHERE score1 IS NOT NULL " +
                             "UNION ALL SELECT score2 FROM CompetitorScores WHERE score2 IS NOT NULL " +
                             "UNION ALL SELECT score3 FROM CompetitorScores WHERE score3 IS NOT NULL " +
                             "UNION ALL SELECT score4 FROM CompetitorScores WHERE score4 IS NOT NULL " +
                             "UNION ALL SELECT score5 FROM CompetitorScores WHERE score5 IS NOT NULL" +
                             ") AS allScores GROUP BY score ORDER BY score";
            Statement freqStmt = conn.createStatement();
            ResultSet freqRs = freqStmt.executeQuery(freqSql);

            Map<Integer, Integer> scoreFrequency = new TreeMap<>();
            while (freqRs.next()) {
                scoreFrequency.put(freqRs.getInt("score"), freqRs.getInt("frequency"));
            }

            if (!scoreFrequency.isEmpty()) {
                sb.append("• Frequency of individual scores:\n");
                StringBuilder scores = new StringBuilder("  Score:     ");
                StringBuilder frequencies = new StringBuilder("  Frequency: ");
                for (Map.Entry<Integer, Integer> entry : scoreFrequency.entrySet()) {
                    scores.append(String.format("%-6d", entry.getKey()));
                    frequencies.append(String.format("%-6d", entry.getValue()));
                }
                sb.append(scores).append("\n").append(frequencies).append("\n");
            }

        } catch (SQLException e) {
            sb.append("Error: ").append(e.getMessage());
        }
        return sb.toString();
    }
}
