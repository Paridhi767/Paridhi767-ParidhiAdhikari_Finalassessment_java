package gui;

import db.DBConnection;
import model.PACompetitor;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

/**
 * Player menu with options to start quiz, view reports, leaderboard.
 * 
 * @author PA
 * @version 1.0
 */
public class PlayerMenuFrame extends JFrame {
    private PACompetitor player;
    private JComboBox<String> levelCombo;
    private JButton startQuizBtn, viewReportsBtn, leaderboardBtn, logoutBtn;

    public PlayerMenuFrame(PACompetitor player) {
        this.player = player;

        setTitle("Player Menu - " + player.getFullName());
        setSize(500, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main Panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(new Color(250, 240, 230));

        // Welcome Label
        JLabel welcomeLabel = new JLabel("Welcome, " + player.getFullName() + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setBounds(130, 20, 300, 25);
        mainPanel.add(welcomeLabel);

        // Current Level Label
        JLabel levelInfoLabel = new JLabel("Current Level: " + player.getLevel());
        levelInfoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        levelInfoLabel.setForeground(Color.GRAY);
        levelInfoLabel.setBounds(180, 45, 200, 20);
        mainPanel.add(levelInfoLabel);

        // Level Selection
        JLabel selectLevelLabel = new JLabel("Select Quiz Level:");
        selectLevelLabel.setBounds(130, 91, 120, 25);
        mainPanel.add(selectLevelLabel);

        levelCombo = new JComboBox<>(new String[]{"Beginner", "Intermediate", "Advanced"});
        levelCombo.setSelectedItem(player.getLevel());
        levelCombo.setBounds(242, 90, 150, 28);
        mainPanel.add(levelCombo);

        // Buttons
        int btnWidth = 150;
        int btnHeight = 35;
        int btnX = 170;

        startQuizBtn = new JButton("Start Quiz");
        startQuizBtn.setBounds(100, 155, btnWidth, btnHeight);
        startQuizBtn.setBackground(new Color(34, 139, 34));
        startQuizBtn.setForeground(Color.WHITE);
        startQuizBtn.setFocusPainted(false);
        startQuizBtn.setOpaque(true);
        startQuizBtn.setBorderPainted(false);
        startQuizBtn.setFont(new Font("Arial", Font.BOLD, 12));
        mainPanel.add(startQuizBtn);

        viewReportsBtn = new JButton("View My Reports");
        viewReportsBtn.setBounds(280, 155, btnWidth, btnHeight);
        viewReportsBtn.setBackground(new Color(189, 183, 107));
        viewReportsBtn.setForeground(Color.WHITE);
        viewReportsBtn.setFocusPainted(false);
        viewReportsBtn.setOpaque(true);
        viewReportsBtn.setBorderPainted(false);
        viewReportsBtn.setFont(new Font("Arial", Font.BOLD, 12));
        mainPanel.add(viewReportsBtn);

        leaderboardBtn = new JButton("Leaderboard");
        leaderboardBtn.setBounds(100, 225, btnWidth, btnHeight);
        leaderboardBtn.setBackground(new Color(70, 130, 180));
        leaderboardBtn.setForeground(Color.WHITE);
        leaderboardBtn.setFocusPainted(false);
        leaderboardBtn.setOpaque(true);
        leaderboardBtn.setBorderPainted(false);
        leaderboardBtn.setFont(new Font("Arial", Font.BOLD, 12));
        mainPanel.add(leaderboardBtn);

        logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(280, 225, btnWidth, btnHeight);
        logoutBtn.setBackground(new Color(220, 53, 69));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setOpaque(true);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 12));
        mainPanel.add(logoutBtn);

        // Button Actions
        startQuizBtn.addActionListener(e -> startQuiz());
        viewReportsBtn.addActionListener(e -> {
            new PlayerReportFrame(player);
        });
        leaderboardBtn.addActionListener(e -> new LeaderboardFrame());
        logoutBtn.addActionListener(e -> logout());

        getContentPane().add(mainPanel);
        setVisible(true);
    }

    private void startQuiz() {
        String selectedLevel = (String) levelCombo.getSelectedItem();
        
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT COUNT(*) as count FROM Questions WHERE difficulty = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, selectedLevel);
            ResultSet rs = ps.executeQuery();
            rs.next();
            
            int questionCount = rs.getInt("count");
            if (questionCount == 0) {
                JOptionPane.showMessageDialog(this,
                    "No questions available for " + selectedLevel + " level.\nPlease try another level.",
                    "No Questions",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                "Start " + selectedLevel + " Quiz?\n(" + questionCount + " questions available)",
                "Start Quiz",
                JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new QuizFrame(player, selectedLevel);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error checking questions: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame();
        }
    }
}
