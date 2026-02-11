package gui;

import db.DBConnection;
import util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

/**
 * Registration frame for new users.
 * 
 * @author PA
 * @version 1.0
 */
public class RegisterFrame extends JFrame {
    private JTextField firstNameField, lastNameField, emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo, levelCombo;
    private JButton registerBtn, backToLoginBtn;

    public RegisterFrame() {
        setTitle("Quiz Application - Register");
        setSize(450, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main Panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(new Color(250, 240, 230));

        // Title
        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(0, 0, 0));
        titleLabel.setBounds(145, 15, 200, 30);
        mainPanel.add(titleLabel);

        // First Name
        JLabel firstNameLabel = new JLabel("First Name:");
        firstNameLabel.setBounds(18, 85, 100, 25);
        mainPanel.add(firstNameLabel);

        firstNameField = new JTextField();
        firstNameField.setBounds(97, 83, 126, 28);
        mainPanel.add(firstNameField);

        // Last Name
        JLabel lastNameLabel = new JLabel("Last Name:");
        lastNameLabel.setBounds(225, 85, 100, 25);
        mainPanel.add(lastNameLabel);

        lastNameField = new JTextField();
        lastNameField.setBounds(301, 83, 126, 28);
        mainPanel.add(lastNameField);

        // Email
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(47, 142, 100, 25);
        mainPanel.add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(97, 140, 126, 28);
        mainPanel.add(emailField);

        // Password
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(225, 142, 100, 25);
        mainPanel.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(301, 140, 126, 28);
        mainPanel.add(passwordField);

        // Role
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setBounds(47, 205, 100, 25);
        mainPanel.add(roleLabel);

        roleCombo = new JComboBox<>(new String[]{"Player", "Admin"});
        roleCombo.setBounds(97, 204, 126, 28);
        mainPanel.add(roleCombo);

        // Level
        JLabel levelLabel = new JLabel("Level:");
        levelLabel.setBounds(256, 205, 100, 25);
        mainPanel.add(levelLabel);

        levelCombo = new JComboBox<>(new String[]{"Beginner", "Intermediate", "Advanced"});
        levelCombo.setBounds(301, 204, 126, 28);
        mainPanel.add(levelCombo);

        // Register Button
        registerBtn = new JButton("Register");
        registerBtn.setBounds(235, 306, 110, 35);
        registerBtn.setBackground(new Color(222, 184, 135));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);
        registerBtn.setOpaque(true);
        registerBtn.setBorderPainted(false);
        registerBtn.setFont(new Font("Arial", Font.BOLD, 12));
        mainPanel.add(registerBtn);

        // Back to Login Button
        backToLoginBtn = new JButton("Back to Login");
        backToLoginBtn.setBounds(97, 306, 120, 35);
        backToLoginBtn.setBackground(new Color(189, 183, 107));
        backToLoginBtn.setForeground(Color.WHITE);
        backToLoginBtn.setFocusPainted(false);
        backToLoginBtn.setOpaque(true);
        backToLoginBtn.setBorderPainted(false);
        backToLoginBtn.setFont(new Font("Arial", Font.BOLD, 12));
        mainPanel.add(backToLoginBtn);

        // Button Actions
        registerBtn.addActionListener(e -> registerUser());
        backToLoginBtn.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        getContentPane().add(mainPanel);
        setVisible(true);
    }

    private void registerUser() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = (String) roleCombo.getSelectedItem();
        String level = (String) levelCombo.getSelectedItem();

        // Validation
        if (!ValidationUtil.isValidName(firstName)) {
            showError(ValidationUtil.getNameErrorMessage());
            return;
        }
        if (!ValidationUtil.isValidName(lastName)) {
            showError(ValidationUtil.getNameErrorMessage());
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            showError(ValidationUtil.getEmailErrorMessage());
            return;
        }
        if (!ValidationUtil.isValidPassword(password)) {
            showError(ValidationUtil.getPasswordErrorMessage());
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            // Check if email already exists
            String checkSql = "SELECT COUNT(*) FROM Users WHERE email = ?";
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setString(1, email);
            ResultSet checkRs = checkPs.executeQuery();
            checkRs.next();
            if (checkRs.getInt(1) > 0) {
                showError("Email already registered. Please use a different email.");
                return;
            }

            // Insert new user
            String sql = "INSERT INTO Users (firstName, lastName, email, password, role, level) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, email);
            ps.setString(4, password);
            ps.setString(5, role);
            ps.setString(6, level);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "Registration successful! Please login.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);

            dispose();
            new LoginFrame();

        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
