package gui;

import db.DBConnection;
import model.PACompetitor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * Player report frame showing score history per level.
 * 
 * @author PA
 * @version 1.0
 */
public class PlayerReportFrame extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private PACompetitor player;

    public PlayerReportFrame(PACompetitor player) {
        this.player = player;

        setTitle("My Reports - " + player.getFullName());
        setSize(800, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main Panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(250, 240, 230));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel titleLabel = new JLabel("My Score Report (Per Level)", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 0, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Player ID", "Player Name", "Quiz Level", "Score 1", "Score 2", "Score 3", "Score 4", "Score 5", "Overall"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.setFont(new Font("Arial", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Info Panel
        JPanel infoPanel = new JPanel();
        infoPanel.setBackground(Color.WHITE);
        mainPanel.add(infoPanel, BorderLayout.SOUTH);

        loadScores();

        getContentPane().add(mainPanel);
        setVisible(true);
    }

    private void loadScores() {
        model.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) {
            // Get scores for each level the player has played
            String sql = "SELECT u.userID, u.firstName, u.lastName, cs.level, " +
                         "cs.score1, cs.score2, cs.score3, cs.score4, cs.score5, cs.roundsPlayed " +
                         "FROM Users u " +
                         "JOIN CompetitorScores cs ON u.userID = cs.competitorID " +
                         "WHERE u.userID = ? " +
                         "ORDER BY cs.level";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, player.getUserID());
            ResultSet rs = ps.executeQuery();

            boolean hasScores = false;
            while (rs.next()) {
                hasScores = true;
                int userID = rs.getInt("userID");
                String name = rs.getString("firstName") + " " + rs.getString("lastName");
                String level = rs.getString("level");
                
                Integer score1 = rs.getObject("score1") != null ? rs.getInt("score1") : null;
                Integer score2 = rs.getObject("score2") != null ? rs.getInt("score2") : null;
                Integer score3 = rs.getObject("score3") != null ? rs.getInt("score3") : null;
                Integer score4 = rs.getObject("score4") != null ? rs.getInt("score4") : null;
                Integer score5 = rs.getObject("score5") != null ? rs.getInt("score5") : null;
                int roundsPlayed = rs.getInt("roundsPlayed");

                // Calculate weighted average
                double overall = 0.0;
                if (roundsPlayed > 0) {
                    Integer[] scores = {score1, score2, score3, score4, score5};
                    double weightedSum = 0;
                    int totalWeight = 0;
                    for (int i = 0; i < roundsPlayed; i++) {
                        if (scores[i] != null) {
                            int weight = i + 1;
                            weightedSum += scores[i] * weight;
                            totalWeight += weight;
                        }
                    }
                    overall = Math.round(weightedSum / totalWeight * 10.0) / 10.0;
                }

                model.addRow(new Object[]{
                    userID,
                    name,
                    level,
                    score1 != null ? score1 : "-",
                    score2 != null ? score2 : "-",
                    score3 != null ? score3 : "-",
                    score4 != null ? score4 : "-",
                    score5 != null ? score5 : "-",
                    overall
                });
            }

            if (!hasScores) {
                // No scores yet - show empty message
                model.addRow(new Object[]{
                    player.getUserID(),
                    player.getFullName(),
                    "No scores yet",
                    "-", "-", "-", "-", "-", 0.0
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error loading scores: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
