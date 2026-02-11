package gui;

import db.DBConnection;
import model.PACompetitor;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

/**
 * Result frame showing quiz completion details.
 * 
 * @author PA
 * @version 1.0
 */
public class ResultFrame extends JFrame {
    private PACompetitor player;
    private int correct, total, score;
    private String level;

    public ResultFrame(PACompetitor player, int correct, int total, int score, String level) {
        this.player = player;
        this.correct = correct;
        this.total = total;
        this.score = score;
        this.level = level;

        setTitle("Quiz Result");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main Panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(new Color(250, 240, 230));

        // Title
        JLabel titleLabel = new JLabel("Quiz Completed!");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 0, 0));
        titleLabel.setBounds(21, 16, 200, 30);
        mainPanel.add(titleLabel);

        // Score Display
        JLabel scoreLabel = new JLabel("Your Score: " + correct + "/" + total);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 20));
        scoreLabel.setBounds(21, 48, 200, 30);
        mainPanel.add(scoreLabel);

        // Performance Message
        String message = getPerformanceMessage();
        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        messageLabel.setBounds(34, 110, 400, 30);
        messageLabel.setHorizontalAlignment(JLabel.CENTER);
        mainPanel.add(messageLabel);

        // Score History
        JLabel historyLabel = new JLabel("Your Score History:");
        historyLabel.setFont(new Font("Arial", Font.BOLD, 14));
        historyLabel.setBounds(170, 195, 200, 25);
        mainPanel.add(historyLabel);
        
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBounds(50, 220, 400, 120);
        mainPanel.add(scrollPane);
        
                // Load score history
                JTextArea historyArea = new JTextArea();
                scrollPane.setColumnHeaderView(historyArea);
                historyArea.setEditable(false);
                historyArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                loadScoreHistory(historyArea);

        // Buttons
        JButton playAgainBtn = new JButton("Play Again");
        playAgainBtn.setBounds(332, 352, 120, 35);
        playAgainBtn.setBackground(new Color(189, 183, 107));
        playAgainBtn.setForeground(Color.WHITE);
        playAgainBtn.setFocusPainted(false);
        playAgainBtn.setOpaque(true);
        playAgainBtn.setBorderPainted(false);
        playAgainBtn.setFont(new Font("Arial", Font.BOLD, 12));
        mainPanel.add(playAgainBtn);

        JButton menuBtn = new JButton("Main Menu");
        menuBtn.setBounds(50, 352, 120, 35);
        menuBtn.setBackground(new Color(222, 184, 135));
        menuBtn.setForeground(Color.WHITE);
        menuBtn.setFocusPainted(false);
        menuBtn.setOpaque(true);
        menuBtn.setBorderPainted(false);
        menuBtn.setFont(new Font("Arial", Font.BOLD, 12));
        mainPanel.add(menuBtn);

        // Check if max rounds reached for THIS LEVEL
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT roundsPlayed FROM CompetitorScores WHERE competitorID = ? AND level = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, player.getUserID());
            ps.setString(2, level);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next() && rs.getInt("roundsPlayed") >= 5) {
                playAgainBtn.setEnabled(false);
                playAgainBtn.setText("Max Reached");
                playAgainBtn.setBackground(Color.GRAY);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Button Actions
        playAgainBtn.addActionListener(e -> {
            dispose();
            new QuizFrame(player, level);
        });

        menuBtn.addActionListener(e -> {
            dispose();
            new PlayerMenuFrame(player);
        });

        getContentPane().add(mainPanel);
        setVisible(true);
    }

    private String getPerformanceMessage() {
        double percentage = (double) correct / total * 100;
        if (percentage >= 80) return "Excellent! Outstanding performance!";
        if (percentage >= 60) return "Good job! Keep practicing!";
        if (percentage >= 40) return "Not bad! Room for improvement.";
        return "Keep trying! Practice makes perfect.";
    }

    private void loadScoreHistory(JTextArea historyArea) {
        StringBuilder sb = new StringBuilder();
        try (Connection conn = DBConnection.getConnection()) {
            // Show score history for THIS LEVEL only
            String sql = "SELECT score1, score2, score3, score4, score5, roundsPlayed " +
                         "FROM CompetitorScores WHERE competitorID = ? AND level = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, player.getUserID());
            ps.setString(2, level);
            ResultSet rs = ps.executeQuery();

            sb.append("Level: ").append(level).append("\n");
            sb.append("-".repeat(25)).append("\n");

            if (rs.next()) {
                int rounds = rs.getInt("roundsPlayed");
                sb.append("Rounds Played: ").append(rounds).append("/5\n");
                sb.append("Rounds Remaining: ").append(5 - rounds).append("\n\n");
                sb.append("Scores: ");
                
                Integer[] scores = new Integer[5];
                scores[0] = rs.getObject("score1") != null ? rs.getInt("score1") : null;
                scores[1] = rs.getObject("score2") != null ? rs.getInt("score2") : null;
                scores[2] = rs.getObject("score3") != null ? rs.getInt("score3") : null;
                scores[3] = rs.getObject("score4") != null ? rs.getInt("score4") : null;
                scores[4] = rs.getObject("score5") != null ? rs.getInt("score5") : null;

                double weightedSum = 0;
                int totalWeight = 0;
                for (int i = 0; i < rounds; i++) {
                    if (scores[i] != null) {
                        sb.append(scores[i]);
                        if (i < rounds - 1) sb.append(", ");
                        int weight = i + 1;
                        weightedSum += scores[i] * weight;
                        totalWeight += weight;
                    }
                }
                
                if (totalWeight > 0) {
                    double overall = Math.round(weightedSum / totalWeight * 10.0) / 10.0;
                    sb.append("\n\nOverall Score (Weighted Avg): ").append(overall);
                }
            } else {
                sb.append("No scores recorded yet for this level.");
            }
        } catch (SQLException e) {
            sb.append("Error loading history: ").append(e.getMessage());
        }
        historyArea.setText(sb.toString());
    }
}
