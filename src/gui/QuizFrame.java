package gui;

import db.DBConnection;
import model.PACompetitor;
import model.Question;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Quiz frame where players answer questions.
 * 
 * @author PA
 * @version 1.0
 */
public class QuizFrame extends JFrame {
    private PACompetitor player;
    private String level;
    private List<Question> questions;
    private int currentIndex = 0;
    private int correctCount = 0;
    private char[] userAnswers;
    
    private JLabel questionLabel, questionNumberLabel;
    private JRadioButton optionA, optionB, optionC, optionD;
    private ButtonGroup optionGroup;
    private JButton prevBtn, nextBtn;
    private JPanel mainPanel;

    public QuizFrame(PACompetitor player, String level) {
        this.player = player;
        this.level = level;
        this.questions = new ArrayList<>();

        setTitle("Quiz - " + level);
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Confirm before closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int confirm = JOptionPane.showConfirmDialog(QuizFrame.this,
                    "Are you sure you want to exit? Your progress will be lost.",
                    "Confirm Exit",
                    JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    dispose();
                    new PlayerMenuFrame(player);
                }
            }
        });

        loadQuestions();
        
        if (questions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No questions available for this level.");
            dispose();
            new PlayerMenuFrame(player);
            return;
        }

        userAnswers = new char[questions.size()];
        
        setupUI();
        displayQuestion();

        setVisible(true);
    }

    private void loadQuestions() {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM Questions WHERE difficulty = ? ORDER BY RAND() LIMIT 10";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, level);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Question q = new Question(
                    rs.getInt("questionID"),
                    rs.getString("questionText"),
                    rs.getString("optionA"),
                    rs.getString("optionB"),
                    rs.getString("optionC"),
                    rs.getString("optionD"),
                    rs.getString("correctOption").charAt(0),
                    rs.getString("difficulty")
                );
                questions.add(q);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void setupUI() {
        mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(new Color(250, 235, 215));

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(null);
        headerPanel.setBounds(0, 0, 700, 50);
        headerPanel.setBackground(new Color(222, 184, 135));

        questionNumberLabel = new JLabel("Question 1 of " + questions.size());
        questionNumberLabel.setFont(new Font("Arial", Font.BOLD, 16));
        questionNumberLabel.setForeground(Color.WHITE);
        questionNumberLabel.setBounds(250, 12, 200, 25);
        headerPanel.add(questionNumberLabel);

        mainPanel.add(headerPanel);

        // Question Label
        questionLabel = new JLabel();
        questionLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        questionLabel.setBounds(30, 70, 640, 60);
        questionLabel.setVerticalAlignment(JLabel.TOP);
        mainPanel.add(questionLabel);

        // Options
        optionA = new JRadioButton();
        optionB = new JRadioButton();
        optionC = new JRadioButton();
        optionD = new JRadioButton();

        optionA.setFont(new Font("Arial", Font.PLAIN, 14));
        optionB.setFont(new Font("Arial", Font.PLAIN, 14));
        optionC.setFont(new Font("Arial", Font.PLAIN, 14));
        optionD.setFont(new Font("Arial", Font.PLAIN, 14));

        optionA.setBackground(Color.WHITE);
        optionB.setBackground(Color.WHITE);
        optionC.setBackground(Color.WHITE);
        optionD.setBackground(Color.WHITE);

        optionA.setBounds(50, 150, 600, 30);
        optionB.setBounds(50, 190, 600, 30);
        optionC.setBounds(50, 230, 600, 30);
        optionD.setBounds(50, 270, 600, 30);

        optionGroup = new ButtonGroup();
        optionGroup.add(optionA);
        optionGroup.add(optionB);
        optionGroup.add(optionC);
        optionGroup.add(optionD);

        mainPanel.add(optionA);
        mainPanel.add(optionB);
        mainPanel.add(optionC);
        mainPanel.add(optionD);

        // Navigation Buttons
        prevBtn = new JButton("Previous");
        prevBtn.setBounds(200, 340, 100, 35);
        prevBtn.setBackground(new Color(222, 184, 135));
        prevBtn.setForeground(new Color(255, 255, 255));
        prevBtn.setFocusPainted(false);
        prevBtn.setOpaque(true);
        prevBtn.setBorderPainted(false);
        prevBtn.setFont(new Font("Arial", Font.BOLD, 12));
        mainPanel.add(prevBtn);

        nextBtn = new JButton("Next");
        nextBtn.setBounds(380, 340, 100, 35);
        nextBtn.setBackground(new Color(222, 184, 135));
        nextBtn.setForeground(Color.WHITE);
        nextBtn.setFocusPainted(false);
        nextBtn.setOpaque(true);
        nextBtn.setBorderPainted(false);
        nextBtn.setFont(new Font("Arial", Font.BOLD, 12));
        mainPanel.add(nextBtn);

        // Button Actions
        prevBtn.addActionListener(e -> previousQuestion());
        nextBtn.addActionListener(e -> nextQuestion());

        getContentPane().add(mainPanel);
    }

    private void displayQuestion() {
        Question q = questions.get(currentIndex);
        
        questionNumberLabel.setText("Question " + (currentIndex + 1) + " of " + questions.size());
        questionLabel.setText("<html>" + q.getQuestionText() + "</html>");
        
        optionA.setText("A) " + q.getOptionA());
        optionB.setText("B) " + q.getOptionB());
        optionC.setText("C) " + q.getOptionC());
        optionD.setText("D) " + q.getOptionD());

        optionGroup.clearSelection();
        
        // Restore previous answer if any
        if (userAnswers[currentIndex] != '\0') {
            switch (userAnswers[currentIndex]) {
                case 'A': optionA.setSelected(true); break;
                case 'B': optionB.setSelected(true); break;
                case 'C': optionC.setSelected(true); break;
                case 'D': optionD.setSelected(true); break;
            }
        }

        prevBtn.setEnabled(currentIndex > 0);
        
        if (currentIndex == questions.size() - 1) {
            nextBtn.setText("Finish");
        } else {
            nextBtn.setText("Next");
        }
    }

    private void saveAnswer() {
        if (optionA.isSelected()) userAnswers[currentIndex] = 'A';
        else if (optionB.isSelected()) userAnswers[currentIndex] = 'B';
        else if (optionC.isSelected()) userAnswers[currentIndex] = 'C';
        else if (optionD.isSelected()) userAnswers[currentIndex] = 'D';
    }

    private void previousQuestion() {
        saveAnswer();
        if (currentIndex > 0) {
            currentIndex--;
            displayQuestion();
        }
    }

    private void nextQuestion() {
        saveAnswer();
        
        if (currentIndex < questions.size() - 1) {
            currentIndex++;
            displayQuestion();
        } else {
            finishQuiz();
        }
    }

    private void finishQuiz() {
        saveAnswer();

        // Calculate score
        correctCount = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (userAnswers[i] == questions.get(i).getCorrectOption()) {
                correctCount++;
            }
        }

        int score = correctCount;

        // Save score to database (per level)
        try (Connection conn = DBConnection.getConnection()) {
            // Check current rounds played for THIS LEVEL
            String checkSql = "SELECT roundsPlayed FROM CompetitorScores WHERE competitorID = ? AND level = ?";
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setInt(1, player.getUserID());
            checkPs.setString(2, level);
            ResultSet checkRs = checkPs.executeQuery();

            int roundsPlayed = 0;
            boolean exists = false;

            if (checkRs.next()) {
                exists = true;
                roundsPlayed = checkRs.getInt("roundsPlayed");
            }

            if (roundsPlayed >= 5) {
                JOptionPane.showMessageDialog(this,
                    "Maximum 5 rounds reached for " + level + " level. Score not saved.",
                    "Limit Reached",
                    JOptionPane.WARNING_MESSAGE);
            } else {
                if (!exists) {
                    // Insert new record for this level
                    String insertSql = "INSERT INTO CompetitorScores (competitorID, level, score1, roundsPlayed) VALUES (?, ?, ?, 1)";
                    PreparedStatement insertPs = conn.prepareStatement(insertSql);
                    insertPs.setInt(1, player.getUserID());
                    insertPs.setString(2, level);
                    insertPs.setInt(3, score);
                    insertPs.executeUpdate();
                } else {
                    // Update existing record for this level
                    String scoreColumn = "score" + (roundsPlayed + 1);
                    String updateSql = "UPDATE CompetitorScores SET " + scoreColumn + " = ?, roundsPlayed = roundsPlayed + 1 WHERE competitorID = ? AND level = ?";
                    PreparedStatement updatePs = conn.prepareStatement(updateSql);
                    updatePs.setInt(1, score);
                    updatePs.setInt(2, player.getUserID());
                    updatePs.setString(3, level);
                    updatePs.executeUpdate();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error saving score: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }

        // Show result
        dispose();
        new ResultFrame(player, correctCount, questions.size(), score, level);
    }
}
