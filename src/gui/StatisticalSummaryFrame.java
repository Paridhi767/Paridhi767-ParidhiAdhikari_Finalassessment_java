package gui;

import db.DBConnection;
import util.CompetitorList;
import model.PACompetitor;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.*;

/**
 * Statistical summary frame showing competition statistics.
 * 
 * @author PA
 * @version 1.0
 */
public class StatisticalSummaryFrame extends JFrame {
    private JTextArea summaryArea;

    public StatisticalSummaryFrame() {
        setTitle("Statistical Summary");
        setSize(550, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(250, 240, 230));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Statistical Summary", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 0, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        summaryArea = new JTextArea();
        summaryArea.setEditable(false);
        summaryArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        summaryArea.setMargin(new Insets(15, 15, 15, 15));
        summaryArea.setBackground(new Color(250, 250, 250));

        JScrollPane scrollPane = new JScrollPane(summaryArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadStatistics());
        buttonPanel.add(refreshBtn);

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());
        buttonPanel.add(closeBtn);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        loadStatistics();

        getContentPane().add(mainPanel);
        setVisible(true);
    }

    private void loadStatistics() {
        StringBuilder sb = new StringBuilder();

        try (Connection conn = DBConnection.getConnection()) {
            String countSql = "SELECT COUNT(DISTINCT userID) as total FROM Users WHERE role = 'Player'";
            Statement countStmt = conn.createStatement();
            ResultSet countRs = countStmt.executeQuery(countSql);
            countRs.next();
            int totalCompetitors = countRs.getInt("total");
            
            sb.append("STATISTICAL SUMMARY\n");
            sb.append("=".repeat(43)).append("\n\n");
            sb.append("* Total number of competitors: ").append(totalCompetitors).append("\n\n");

            // Get highest scorer using weighted average
            ArrayList<PACompetitor> all = CompetitorList.getAllCompetitors();
            PACompetitor highest = null;
            for (PACompetitor comp : all) {
                if (highest == null || comp.getOverallScore() > highest.getOverallScore()) {
                    highest = comp;
                }
            }

            if (highest != null) {
                sb.append("* Competitor with the highest score:\n");
                sb.append("  ").append(highest.getName().getFullName())
                  .append(" with an overall score of ").append(highest.getOverallScore()).append("\n\n");
            } else {
                sb.append("* No scores recorded yet.\n\n");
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
                sb.append("* Frequency of individual scores:\n\n");
                
                StringBuilder scores = new StringBuilder("  Score:     ");
                StringBuilder frequencies = new StringBuilder("  Frequency: ");

                for (Map.Entry<Integer, Integer> entry : scoreFrequency.entrySet()) {
                    scores.append(String.format("%-6d", entry.getKey()));
                    frequencies.append(String.format("%-6d", entry.getValue()));
                }

                sb.append(scores.toString()).append("\n");
                sb.append(frequencies.toString()).append("\n\n");

                sb.append("-".repeat(43)).append("\n");
                sb.append("Additional Statistics:\n\n");

                // Total rounds played
                String totalRoundsSql = "SELECT SUM(roundsPlayed) as total FROM CompetitorScores";
                Statement totalRoundsStmt = conn.createStatement();
                ResultSet totalRoundsRs = totalRoundsStmt.executeQuery(totalRoundsSql);
                totalRoundsRs.next();
                sb.append("* Total rounds played: ").append(totalRoundsRs.getInt("total")).append("\n");

                // Average score
                String avgSql = "SELECT AVG(score) as avg FROM (" +
                                "SELECT score1 as score FROM CompetitorScores WHERE score1 IS NOT NULL " +
                                "UNION ALL SELECT score2 FROM CompetitorScores WHERE score2 IS NOT NULL " +
                                "UNION ALL SELECT score3 FROM CompetitorScores WHERE score3 IS NOT NULL " +
                                "UNION ALL SELECT score4 FROM CompetitorScores WHERE score4 IS NOT NULL " +
                                "UNION ALL SELECT score5 FROM CompetitorScores WHERE score5 IS NOT NULL" +
                                ") AS allScores";
                Statement avgStmt = conn.createStatement();
                ResultSet avgRs = avgStmt.executeQuery(avgSql);
                avgRs.next();
                double avgAll = Math.round(avgRs.getDouble("avg") * 10.0) / 10.0;
                sb.append("* Average score (all rounds): ").append(avgAll).append("\n");

                // Players by level
                sb.append("\n* Players by Level:\n");
                String[] levels = {"Beginner", "Intermediate", "Advanced"};
                for (String level : levels) {
                    String levelSql = "SELECT COUNT(*) as count FROM Users WHERE role = 'Player' AND level = ?";
                    PreparedStatement levelPs = conn.prepareStatement(levelSql);
                    levelPs.setString(1, level);
                    ResultSet levelRs = levelPs.executeQuery();
                    levelRs.next();
                    sb.append("  - ").append(level).append(": ").append(levelRs.getInt("count")).append(" players\n");
                }
            }

            sb.append("\n").append("=".repeat(43)).append("\n");

        } catch (SQLException e) {
            sb.append("Error loading statistics: ").append(e.getMessage());
            e.printStackTrace();
        }

        summaryArea.setText(sb.toString());
        summaryArea.setCaretPosition(0);
    }
}
