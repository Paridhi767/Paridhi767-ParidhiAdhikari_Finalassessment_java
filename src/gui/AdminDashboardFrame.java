package gui;

import model.User;

import javax.swing.*;
import java.awt.*;

/**
 * Admin dashboard with options to manage questions, view scores, etc.
 * 
 * @author PA
 * @version 1.0
 */
public class AdminDashboardFrame extends JFrame {
    private User admin;
    private JButton manageQuestionsBtn, viewScoresBtn, leaderboardBtn, statisticsBtn, consoleReportBtn, logoutBtn;

    public AdminDashboardFrame(User admin) {
        this.admin = admin;

        setTitle("Admin Dashboard - " + admin.getFullName());
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main Panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(new Color(250, 240, 230));

        // Welcome Label
        JLabel welcomeLabel = new JLabel("Welcome, " + admin.getFullName() + " (Admin)");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setBounds(100, 20, 300, 30);
        mainPanel.add(welcomeLabel);

        // Dashboard Title
        JLabel dashboardLabel = new JLabel("Dashboard Menu");
        dashboardLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        dashboardLabel.setForeground(Color.GRAY);
        dashboardLabel.setBounds(183, 55, 150, 20);
        mainPanel.add(dashboardLabel);

        // Buttons
        int btnWidth = 200;
        int btnHeight = 40;
        int btnX = 150;

        // Manage Questions Button
        manageQuestionsBtn = new JButton("Manage Questions");
        manageQuestionsBtn.setBackground(new Color(222, 184, 135));
        manageQuestionsBtn.setBounds(42, 154, btnWidth, btnHeight);
        manageQuestionsBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        manageQuestionsBtn.setFocusPainted(false);
        mainPanel.add(manageQuestionsBtn);

        // View Scores Button
        viewScoresBtn = new JButton("View Scores");
        viewScoresBtn.setBounds(266, 154, btnWidth, btnHeight);
        viewScoresBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        viewScoresBtn.setFocusPainted(false);
        mainPanel.add(viewScoresBtn);

        // Leaderboard Button
        leaderboardBtn = new JButton("Leaderboard");
        leaderboardBtn.setBounds(42, 231, btnWidth, btnHeight);
        leaderboardBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        leaderboardBtn.setFocusPainted(false);
        mainPanel.add(leaderboardBtn);

        // Statistical Summary Button
        statisticsBtn = new JButton("Statistical Summary");
        statisticsBtn.setBounds(266, 231, btnWidth, btnHeight);
        statisticsBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        statisticsBtn.setFocusPainted(false);
        mainPanel.add(statisticsBtn);

        // Console Reports Button
        consoleReportBtn = new JButton("Console Reports");
        consoleReportBtn.setBounds(42, 316, btnWidth, btnHeight);
        consoleReportBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        consoleReportBtn.setBackground(new Color(0, 128, 0));
        consoleReportBtn.setForeground(Color.WHITE);
        consoleReportBtn.setFocusPainted(false);
        consoleReportBtn.setOpaque(true);
        consoleReportBtn.setBorderPainted(false);
        mainPanel.add(consoleReportBtn);

        // Logout Button
        logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(266, 316, btnWidth, btnHeight);
        logoutBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        logoutBtn.setBackground(new Color(220, 53, 69));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setOpaque(true);
        logoutBtn.setBorderPainted(false);
        mainPanel.add(logoutBtn);

        // Button Actions
        manageQuestionsBtn.addActionListener(e -> {
            new ManageQuestionsFrame(this);
        });

        viewScoresBtn.addActionListener(e -> {
            new ViewScoresFrame();
        });

        leaderboardBtn.addActionListener(e -> {
            new LeaderboardFrame();
        });

        statisticsBtn.addActionListener(e -> {
            new StatisticalSummaryFrame();
        });

        consoleReportBtn.addActionListener(e -> {
            System.out.println("\n=== Console Reports Accessed from GUI ===\n");
            Manager.runConsoleMenu();
        });

        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame();
            }
        });

        getContentPane().add(mainPanel);
        setVisible(true);
    }
}
