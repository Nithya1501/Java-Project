import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.Console;
import java.sql.*;


public class GradingSystem extends JFrame implements ActionListener {
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            ex.printStackTrace();
            System.out.println("MySQL JDBC Driver not found. Please include it in your library path!");
            JOptionPane.showMessageDialog(null, "MySQL JDBC driver not found. Add the connector JAR to the classpath.",
                                        "Driver Not Found", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 🔹 Database connection details
    private final String DB_URL = "jdbc:mysql://127.0.0.1:3306/grading_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private final String USER = "root";        
    private final String PASS = "1234";        

    // 🔹 UI Components
    private JTextField nameField, sub1Field, sub2Field, sub3Field;
    private JLabel totalLabel, avgLabel, gradeLabel;
    private JButton calcBtn, saveBtn, clearBtn;

    // 🔹 Constructor
    public GradingSystem() {
        setTitle("Student Grading System");
        setSize(450, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Using JPanel with GridLayout for better organization
        JPanel mainPanel = new JPanel(new GridLayout(9, 2, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // UI Setup - Input Fields
        mainPanel.add(new JLabel("Student Name:"));
        nameField = new JTextField();
        mainPanel.add(nameField);

        mainPanel.add(new JLabel("Subject 1 Marks:"));
        sub1Field = new JTextField();
        mainPanel.add(sub1Field);

        mainPanel.add(new JLabel("Subject 2 Marks:"));
        sub2Field = new JTextField();
        mainPanel.add(sub2Field);

        mainPanel.add(new JLabel("Subject 3 Marks:"));
        sub3Field = new JTextField();
        mainPanel.add(sub3Field);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 5, 0));
        calcBtn = new JButton("Calculate Grade");
        saveBtn = new JButton("Save to Database");
        clearBtn = new JButton("Clear");
        
        // Add buttons to mainPanel in proper grid cells
        mainPanel.add(calcBtn);
        mainPanel.add(saveBtn);
        mainPanel.add(clearBtn);
        mainPanel.add(new JLabel("")); // Empty cell for grid alignment

        // Results Labels with proper alignment
        mainPanel.add(new JLabel("Total Marks:"));
        totalLabel = new JLabel("", SwingConstants.LEFT);
        mainPanel.add(totalLabel);

        mainPanel.add(new JLabel("Average:"));
        avgLabel = new JLabel("", SwingConstants.LEFT);
        mainPanel.add(avgLabel);

        mainPanel.add(new JLabel("Grade:"));
        gradeLabel = new JLabel("", SwingConstants.LEFT);
        mainPanel.add(gradeLabel);

        // Add action listeners
        calcBtn.addActionListener(this);
        saveBtn.addActionListener(this);
        clearBtn.addActionListener(this);

        // Add main panel to frame
        add(mainPanel);
        setVisible(true);
    }

    // 🔹 Button Actions
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == calcBtn) {
            calculateGrade();
        } else if (e.getSource() == saveBtn) {
            saveToDatabase();
        } else if (e.getSource() == clearBtn) {
            clearFields();
        } 
    }

    // 🔹 Calculate Grade
    private void calculateGrade() {
        try {
            int m1 = Integer.parseInt(sub1Field.getText());
            int m2 = Integer.parseInt(sub2Field.getText());
            int m3 = Integer.parseInt(sub3Field.getText());

            int total = m1 + m2 + m3;
            double avg = total / 3.0;
            String grade;

            if (avg >= 90) grade = "A+";
            else if (avg >= 80) grade = "A";
            else if (avg >= 70) grade = "B";
            else if (avg >= 60) grade = "C";
            else if (avg >= 50) grade = "D";
            else grade = "F";

            totalLabel.setText(String.valueOf(total));
            avgLabel.setText(String.format("%.2f", avg));
            gradeLabel.setText(grade);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric marks!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 🔹 Save Data to MySQL
    private void saveToDatabase() {
        String name = nameField.getText().trim();
        if (name.isEmpty() || totalLabel.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please calculate grade before saving!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int sub1 = Integer.parseInt(sub1Field.getText());
        int sub2 = Integer.parseInt(sub2Field.getText());
        int sub3 = Integer.parseInt(sub3Field.getText());
        int total = Integer.parseInt(totalLabel.getText());
        double avg = Double.parseDouble(avgLabel.getText());
        String grade = gradeLabel.getText();

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            String sql = "INSERT INTO students (name, sub1, sub2, sub3, total, average, grade) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setInt(2, sub1);
            stmt.setInt(3, sub2);
            stmt.setInt(4, sub3);
            stmt.setInt(5, total);
            stmt.setDouble(6, avg);
            stmt.setString(7, grade);

            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data saved successfully!");

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 🔹 Clear All Fields
    private void clearFields() {
        nameField.setText("");
        sub1Field.setText("");
        sub2Field.setText("");
        sub3Field.setText("");
        totalLabel.setText("");
        avgLabel.setText("");
        gradeLabel.setText("");
    }

    // 🔹 Main Method
    public static void main(String[] args) {
        SwingUtilities.invokeLater(GradingSystem::new);
    }
}
