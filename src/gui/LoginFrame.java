package gui;

import db.DBConnection;
import model.User;
import model.PACompetitor;
import util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

/**
 * Login frame for user authentication.
 * 
 * @author PA
 * @version 1.0
 */
public class LoginFrame extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginBtn, registerBtn;

    public LoginFrame() {
        setTitle("Quiz Application - Login");
        setSize(450, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main Panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(new Color(250, 240, 230));

        // Title
        JLabel titleLabel = new JLabel("Quiz Competition");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 0, 0));
        titleLabel.setBounds(130, 20, 250, 30);
        mainPanel.add(titleLabel);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Login to continue");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(0, 0, 0));
        subtitleLabel.setBounds(166, 47, 150, 20);
        mainPanel.add(subtitleLabel);

        // Email Label and Field
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(32, 93, 80, 25);
        mainPanel.add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(101, 90, 200, 30);
        mainPanel.add(emailField);

        // Password Label and Field
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(32, 133, 80, 25);
        mainPanel.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(101, 130, 200, 30);
        mainPanel.add(passwordField);

        // Login Button
        loginBtn = new JButton("Login");
        loginBtn.setBounds(190, 198, 90, 35);
        loginBtn.setBackground(new Color(25, 25, 112));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setOpaque(true);
        loginBtn.setBorderPainted(false);
        loginBtn.setFont(new Font("Arial", Font.BOLD, 12));
        mainPanel.add(loginBtn);

        // Register Button
        registerBtn = new JButton("Register");
        registerBtn.setBounds(51, 198, 100, 35);
        registerBtn.setBackground(new Color(0, 128, 0));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);
        registerBtn.setOpaque(true);
        registerBtn.setBorderPainted(false);
        registerBtn.setFont(new Font("Arial", Font.BOLD, 12));
        mainPanel.add(registerBtn);

        // Button Actions
        loginBtn.addActionListener(e -> loginUser());
        registerBtn.addActionListener(e -> {
            dispose();
            new RegisterFrame();
        });

        // Enter key to login
        passwordField.addActionListener(e -> loginUser());

        getContentPane().add(mainPanel);
        setVisible(true);
    }

    private void loginUser() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Validation
        if (!ValidationUtil.isNotEmpty(email) || !ValidationUtil.isNotEmpty(password)) {
            showError("Please enter both email and password.");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM Users WHERE email = ? AND password = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                showError("Invalid email or password.");
                return;
            }

            int userID = rs.getInt("userID");
            String firstName = rs.getString("firstName");
            String lastName = rs.getString("lastName");
            String role = rs.getString("role");
            String level = rs.getString("level");

            if (role.equalsIgnoreCase("Admin")) {
                User admin = new User(userID, firstName, lastName, email, password, role);
                dispose();
                new AdminDashboardFrame(admin);
            } else {
                PACompetitor player = new PACompetitor(userID, firstName, lastName, email, password, level);
                dispose();
                new PlayerMenuFrame(player);
            }

        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
