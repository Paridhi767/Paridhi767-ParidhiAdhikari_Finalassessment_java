package gui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;

/**
 * Leaderboard frame showing rankings by level.
 * 
 * @author PA
 * @version 1.0
 */
public class LeaderboardFrame extends JFrame {
    private JTabbedPane tabbedPane;

    public LeaderboardFrame() {
        setTitle("Leaderboard");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(250, 240, 230));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Competition Leaderboard", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(0, 0, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("All", createLeaderboardPanel(null));
        tabbedPane.addTab("Beginner", createLeaderboardPanel("Beginner"));
        tabbedPane.addTab("Intermediate", createLeaderboardPanel("Intermediate"));
        tabbedPane.addTab("Advanced", createLeaderboardPanel("Advanced"));

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        getContentPane().add(mainPanel);
        setVisible(true);
    }

    private JPanel createLeaderboardPanel(String levelFilter) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columns = {"Rank", "Player ID", "Name", "Level", "Scores", "Overall"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.setFont(new Font("Arial", Font.PLAIN, 12));

        loadLeaderboard(model, levelFilter);

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadLeaderboard(DefaultTableModel model, String levelFilter) {
        java.util.List<Object[]> rows = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection()) {
            // Query shows scores per level (cs.level is the quiz level played)
            String sql = "SELECT u.userID, u.firstName, u.lastName, cs.level, " +
                         "cs.score1, cs.score2, cs.score3, cs.score4, cs.score5, cs.roundsPlayed " +
                         "FROM Users u " +
                         "JOIN CompetitorScores cs ON u.userID = cs.competitorID " +
                         "WHERE u.role = 'Player' AND cs.roundsPlayed > 0";
            
            if (levelFilter != null) {
                sql += " AND cs.level = ?";
            }

            PreparedStatement ps = conn.prepareStatement(sql);
            if (levelFilter != null) {
                ps.setString(1, levelFilter);
            }
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int userID = rs.getInt("userID");
                String name = rs.getString("firstName") + " " + rs.getString("lastName");
                String level = rs.getString("level");
                int roundsPlayed = rs.getInt("roundsPlayed");

                Integer[] scores = new Integer[5];
                scores[0] = rs.getObject("score1") != null ? rs.getInt("score1") : null;
                scores[1] = rs.getObject("score2") != null ? rs.getInt("score2") : null;
                scores[2] = rs.getObject("score3") != null ? rs.getInt("score3") : null;
                scores[3] = rs.getObject("score4") != null ? rs.getInt("score4") : null;
                scores[4] = rs.getObject("score5") != null ? rs.getInt("score5") : null;

                StringBuilder scoresStr = new StringBuilder();
                double weightedSum = 0;
                int totalWeight = 0;

                for (int i = 0; i < roundsPlayed; i++) {
                    if (scores[i] != null) {
                        if (scoresStr.length() > 0) scoresStr.append(", ");
                        scoresStr.append(scores[i]);
                        int weight = i + 1;
                        weightedSum += scores[i] * weight;
                        totalWeight += weight;
                    }
                }

                double avgScore = totalWeight > 0 ? Math.round(weightedSum / totalWeight * 10.0) / 10.0 : 0;

                rows.add(new Object[]{userID, name, level, scoresStr.toString(), avgScore});
            }

            // Sort by overall score descending
            rows.sort((a, b) -> Double.compare((Double) b[4], (Double) a[4]));

            // Add to table with rank
            int rank = 1;
            for (Object[] row : rows) {
                model.addRow(new Object[]{rank++, row[0], row[1], row[2], row[3], row[4]});
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
