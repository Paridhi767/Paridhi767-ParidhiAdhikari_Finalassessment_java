package gui;

import db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

/**
 * Frame for adding new questions.
 * 
 * @author PA
 * @version 1.0
 */
public class AddQuestionFrame extends JFrame {
    private JTextArea questionField;
    private JTextField optionAField, optionBField, optionCField, optionDField;
    private JComboBox<String> correctCombo, levelCombo;
    private ManageQuestionsFrame parentFrame;

    public AddQuestionFrame(ManageQuestionsFrame parent) {
        this.parentFrame = parent;

        setTitle("Add New Question");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(new Color(250, 240, 230));

        JLabel titleLabel = new JLabel("Add New Question");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBounds(170, 13, 200, 25);
        mainPanel.add(titleLabel);

        JLabel questionLabel = new JLabel("Question:");
        questionLabel.setBounds(30, 50, 80, 25);
        mainPanel.add(questionLabel);

        questionField = new JTextArea();
        questionField.setLineWrap(true);
        JScrollPane qScroll = new JScrollPane(questionField);
        qScroll.setBounds(120, 50, 340, 60);
        mainPanel.add(qScroll);

        JLabel optALabel = new JLabel("Option A:");
        optALabel.setBounds(30, 125, 80, 25);
        mainPanel.add(optALabel);
        optionAField = new JTextField();
        optionAField.setBounds(120, 120, 130, 28);
        mainPanel.add(optionAField);

        JLabel optBLabel = new JLabel("Option B:");
        optBLabel.setBounds(262, 125, 80, 25);
        mainPanel.add(optBLabel);
        optionBField = new JTextField();
        optionBField.setBounds(330, 122, 130, 28);
        mainPanel.add(optionBField);

        JLabel optCLabel = new JLabel("Option C:");
        optCLabel.setBounds(30, 190, 80, 25);
        mainPanel.add(optCLabel);
        optionCField = new JTextField();
        optionCField.setBounds(120, 190, 130, 28);
        mainPanel.add(optionCField);

        JLabel optDLabel = new JLabel("Option D:");
        optDLabel.setBounds(262, 190, 80, 25);
        mainPanel.add(optDLabel);
        optionDField = new JTextField();
        optionDField.setBounds(330, 188, 130, 28);
        mainPanel.add(optionDField);

        JLabel correctLabel = new JLabel("Correct:");
        correctLabel.setBounds(30, 265, 80, 25);
        mainPanel.add(correctLabel);
        correctCombo = new JComboBox<>(new String[]{"A", "B", "C", "D"});
        correctCombo.setBounds(120, 265, 100, 28);
        mainPanel.add(correctCombo);

        JLabel levelLabel = new JLabel("Level:");
        levelLabel.setBounds(262, 265, 60, 25);
        mainPanel.add(levelLabel);
        levelCombo = new JComboBox<>(new String[]{"Beginner", "Intermediate", "Advanced"});
        levelCombo.setBounds(330, 264, 150, 28);
        mainPanel.add(levelCombo);

        JButton addBtn = new JButton("Add Question");
        addBtn.setBounds(120, 340, 130, 35);
        addBtn.setBackground(new Color(34, 139, 34));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.setOpaque(true);
        addBtn.setBorderPainted(false);
        mainPanel.add(addBtn);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBounds(270, 340, 100, 35);
        cancelBtn.setBackground(new Color(70, 70, 70));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setOpaque(true);
        cancelBtn.setBorderPainted(false);
        mainPanel.add(cancelBtn);

        addBtn.addActionListener(e -> addQuestion());
        cancelBtn.addActionListener(e -> dispose());

        getContentPane().add(mainPanel);
        setVisible(true);
    }

    private void addQuestion() {
        String question = questionField.getText().trim();
        String optA = optionAField.getText().trim();
        String optB = optionBField.getText().trim();
        String optC = optionCField.getText().trim();
        String optD = optionDField.getText().trim();
        String correct = (String) correctCombo.getSelectedItem();
        String level = (String) levelCombo.getSelectedItem();

        if (question.isEmpty() || optA.isEmpty() || optB.isEmpty() || optC.isEmpty() || optD.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO Questions (questionText, optionA, optionB, optionC, optionD, correctOption, difficulty) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, question);
            ps.setString(2, optA);
            ps.setString(3, optB);
            ps.setString(4, optC);
            ps.setString(5, optD);
            ps.setString(6, correct);
            ps.setString(7, level);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Question added successfully!");
            parentFrame.loadQuestions();
            dispose();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding question: " + e.getMessage());
        }
    }
}
