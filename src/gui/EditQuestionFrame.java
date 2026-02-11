package gui;

import db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

/**
 * Frame for editing existing questions.
 * 
 * @author PA
 * @version 1.0
 */
public class EditQuestionFrame extends JFrame {
    private JTextArea questionField;
    private JTextField optionAField, optionBField, optionCField, optionDField;
    private JComboBox<String> correctCombo, levelCombo;
    private ManageQuestionsFrame parentFrame;
    private int questionID;

    public EditQuestionFrame(ManageQuestionsFrame parent, int questionID) {
        this.parentFrame = parent;
        this.questionID = questionID;

        setTitle("Edit Question");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(new Color(250, 240, 230));

        JLabel titleLabel = new JLabel("Edit Question");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBounds(202, 6, 200, 25);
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
        optALabel.setBounds(30, 120, 80, 25);
        mainPanel.add(optALabel);
        optionAField = new JTextField();
        optionAField.setBounds(120, 120, 130, 28);
        mainPanel.add(optionAField);

        JLabel optBLabel = new JLabel("Option B:");
        optBLabel.setBounds(268, 122, 80, 25);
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
        optDLabel.setBounds(268, 190, 80, 25);
        mainPanel.add(optDLabel);
        optionDField = new JTextField();
        optionDField.setBounds(330, 190, 130, 28);
        mainPanel.add(optionDField);

        JLabel correctLabel = new JLabel("Correct:");
        correctLabel.setBounds(30, 265, 80, 25);
        mainPanel.add(correctLabel);
        correctCombo = new JComboBox<>(new String[]{"A", "B", "C", "D"});
        correctCombo.setBounds(120, 265, 100, 28);
        mainPanel.add(correctCombo);

        JLabel levelLabel = new JLabel("Level:");
        levelLabel.setBounds(286, 265, 60, 25);
        mainPanel.add(levelLabel);
        levelCombo = new JComboBox<>(new String[]{"Beginner", "Intermediate", "Advanced"});
        levelCombo.setBounds(330, 264, 150, 28);
        mainPanel.add(levelCombo);

        JButton saveBtn = new JButton("Save Changes");
        saveBtn.setBounds(120, 347, 130, 35);
        saveBtn.setBackground(new Color(0, 100, 0));
        saveBtn.setForeground(new Color(255, 255, 255));
        saveBtn.setFocusPainted(false);
        saveBtn.setOpaque(true);
        saveBtn.setBorderPainted(false);
        mainPanel.add(saveBtn);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBounds(280, 347, 100, 35);
        cancelBtn.setBackground(new Color(70, 70, 70));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setOpaque(true);
        cancelBtn.setBorderPainted(false);
        mainPanel.add(cancelBtn);

        saveBtn.addActionListener(e -> saveQuestion());
        cancelBtn.addActionListener(e -> dispose());

        loadQuestion();

        getContentPane().add(mainPanel);
        setVisible(true);
    }

    private void loadQuestion() {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM Questions WHERE questionID = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, questionID);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                questionField.setText(rs.getString("questionText"));
                optionAField.setText(rs.getString("optionA"));
                optionBField.setText(rs.getString("optionB"));
                optionCField.setText(rs.getString("optionC"));
                optionDField.setText(rs.getString("optionD"));
                correctCombo.setSelectedItem(rs.getString("correctOption"));
                levelCombo.setSelectedItem(rs.getString("difficulty"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void saveQuestion() {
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
            String sql = "UPDATE Questions SET questionText=?, optionA=?, optionB=?, optionC=?, optionD=?, correctOption=?, difficulty=? WHERE questionID=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, question);
            ps.setString(2, optA);
            ps.setString(3, optB);
            ps.setString(4, optC);
            ps.setString(5, optD);
            ps.setString(6, correct);
            ps.setString(7, level);
            ps.setInt(8, questionID);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Question updated successfully!");
            parentFrame.loadQuestions();
            dispose();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating question: " + e.getMessage());
        }
    }
}
