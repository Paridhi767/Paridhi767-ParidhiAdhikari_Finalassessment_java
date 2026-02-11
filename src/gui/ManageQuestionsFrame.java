package gui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * Frame for managing quiz questions (Add, Edit, Delete).
 * 
 * @author PA
 * @version 1.0
 */
public class ManageQuestionsFrame extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JFrame parentFrame;

    public ManageQuestionsFrame(JFrame parent) {
        this.parentFrame = parent;

        setTitle("Manage Questions");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(250, 240, 230));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Manage Questions", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 0, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Question", "A", "B", "C", "D", "Correct", "Level"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(25);
        table.getColumnModel().getColumn(0).setPreferredWidth(30);
        table.getColumnModel().getColumn(1).setPreferredWidth(250);

        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);

        JButton addBtn = new JButton("Add Question");
        addBtn.setBackground(new Color(34, 139, 34));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.setOpaque(true);
        addBtn.setBorderPainted(false);
        buttonPanel.add(addBtn);

        JButton editBtn = new JButton("Edit Question");
        editBtn.setBackground(new Color(70, 130, 180));
        editBtn.setForeground(new Color(255, 255, 255));
        editBtn.setFocusPainted(false);
        editBtn.setOpaque(true);
        editBtn.setBorderPainted(false);
        buttonPanel.add(editBtn);

        JButton deleteBtn = new JButton("Delete Question");
        deleteBtn.setBackground(new Color(220, 53, 69));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFocusPainted(false);
        deleteBtn.setOpaque(true);
        deleteBtn.setBorderPainted(false);
        buttonPanel.add(deleteBtn);

        JButton backBtn = new JButton("Back");
        backBtn.setBackground(new Color(70, 70, 70));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setOpaque(true);
        backBtn.setBorderPainted(false);
        buttonPanel.add(backBtn);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> new AddQuestionFrame(this));
        editBtn.addActionListener(e -> editQuestion());
        deleteBtn.addActionListener(e -> deleteQuestion());
        backBtn.addActionListener(e -> dispose());

        loadQuestions();

        getContentPane().add(mainPanel);
        setVisible(true);
    }

    public void loadQuestions() {
        model.setRowCount(0);
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM Questions ORDER BY questionID";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("questionID"),
                    rs.getString("questionText"),
                    rs.getString("optionA"),
                    rs.getString("optionB"),
                    rs.getString("optionC"),
                    rs.getString("optionD"),
                    rs.getString("correctOption"),
                    rs.getString("difficulty")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void editQuestion() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a question to edit.");
            return;
        }
        int questionID = (int) model.getValueAt(row, 0);
        new EditQuestionFrame(this, questionID);
    }

    private void deleteQuestion() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a question to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this question?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            int questionID = (int) model.getValueAt(row, 0);
            try (Connection conn = DBConnection.getConnection()) {
                String sql = "DELETE FROM Questions WHERE questionID = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, questionID);
                ps.executeUpdate();
                loadQuestions();
                JOptionPane.showMessageDialog(this, "Question deleted successfully!");
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error deleting question: " + e.getMessage());
            }
        }
    }
}
