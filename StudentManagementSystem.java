// ================= IMPORT LIBRARIES =================
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// ================= MAIN CLASS =================
public class StudentManagementSystem extends JFrame implements ActionListener {

    // ===== INPUT FIELDS =====
    JTextField idField, nameField, ageField, emailField, courseField, searchField;

    // ===== TABLE =====
    JTable table;
    DefaultTableModel model;

    // ===== DATABASE CONNECTION =====
    Connection conn;

    // ===== BUTTONS =====
    JButton addBtn, updateBtn, deleteBtn, viewBtn, searchBtn, exportBtn, clearBtn;

    // ================= CONSTRUCTOR =================
    public StudentManagementSystem() {

        // Window settings
        setTitle("Student Management System");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Theme colors
        Color bg = new Color(30, 30, 30);
        Color fg = Color.WHITE;

        // ================= FORM PANEL =================
        JPanel form = new JPanel(new GridLayout(3, 4, 10, 10));
        form.setBackground(bg);

        // Initialize fields
        idField = field(bg, fg);
        nameField = field(bg, fg);
        ageField = field(bg, fg);
        emailField = field(bg, fg);
        courseField = field(bg, fg);
        searchField = field(bg, fg);

        // Add labels + fields
        form.add(label("ID", fg)); form.add(idField);
        form.add(label("Name", fg)); form.add(nameField);
        form.add(label("Age", fg)); form.add(ageField);
        form.add(label("Email", fg)); form.add(emailField);
        form.add(label("Course", fg)); form.add(courseField);
        form.add(label("Search", fg)); form.add(searchField);

        add(form, BorderLayout.NORTH);

        // ================= TABLE =================
        model = new DefaultTableModel(
                new String[]{"ID", "Name", "Age", "Email", "Course"}, 0);

        table = new JTable(model);
        table.setBackground(bg);
        table.setForeground(fg);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Auto-fill form when row clicked
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();

                idField.setText(model.getValueAt(row, 0).toString());
                nameField.setText(model.getValueAt(row, 1).toString());
                ageField.setText(model.getValueAt(row, 2).toString());
                emailField.setText(model.getValueAt(row, 3).toString());
                courseField.setText(model.getValueAt(row, 4).toString());
            }
        });

        // ================= BUTTON PANEL =================
        JPanel buttons = new JPanel();
        buttons.setBackground(bg);

        // Create buttons
        addBtn = button("➕ Add");
        updateBtn = button("✏ Update");
        deleteBtn = button("🗑 Delete");
        viewBtn = button("📋 View");
        searchBtn = button("🔍 Search");
        exportBtn = button("📤 CSV");
        clearBtn = button("🧹 Clear");

        // Add buttons to panel
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(viewBtn);
        buttons.add(searchBtn);
        buttons.add(exportBtn);
        buttons.add(clearBtn);

        add(buttons, BorderLayout.SOUTH);

        // Event listeners
        addBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        viewBtn.addActionListener(this);
        searchBtn.addActionListener(this);
        exportBtn.addActionListener(this);
        clearBtn.addActionListener(this);

        // DB + initial load
        connectDB();
        loadTable();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    // ================= TEXT FIELD STYLE =================
    JTextField field(Color bg, Color fg) {
        JTextField f = new JTextField();
        f.setBackground(bg);
        f.setForeground(fg);
        f.setCaretColor(Color.WHITE);
        return f;
    }

    // ================= LABEL STYLE =================
    JLabel label(String t, Color fg) {
        JLabel l = new JLabel(t);
        l.setForeground(fg);
        return l;
    }

    // ================= BUTTON STYLE =================
    JButton button(String text) {
        JButton btn = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(0, 153, 255),
                        0, getHeight(), new Color(0, 102, 204));

                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);

                super.paintComponent(g);
            }
        };

        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return btn;
    }

    // ================= DATABASE CONNECTION =================
    void connectDB() {
        try {
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/studentdb",
                    "root",
                    "root123");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    // ================= EVENT HANDLING =================
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn) add();
        if (e.getSource() == updateBtn) update();
        if (e.getSource() == deleteBtn) delete();
        if (e.getSource() == viewBtn) loadTable();
        if (e.getSource() == searchBtn) search();
        if (e.getSource() == exportBtn) exportCSV();
        if (e.getSource() == clearBtn) clearFields();
    }

    // ================= VALIDATION =================
    boolean validateFields() {
        if (idField.getText().isEmpty() ||
                nameField.getText().isEmpty() ||
                ageField.getText().isEmpty() ||
                emailField.getText().isEmpty() ||
                courseField.getText().isEmpty()) {

            JOptionPane.showMessageDialog(this, "All fields are required!");
            return false;
        }

        try {
            Integer.parseInt(idField.getText());
            Integer.parseInt(ageField.getText());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "ID and Age must be numbers!");
            return false;
        }

        if (!emailField.getText().contains("@")) {
            JOptionPane.showMessageDialog(this, "Invalid Email!");
            return false;
        }

        return true;
    }

    // ================= ADD STUDENT =================
    void add() {
        if (!validateFields()) return;

        try {
            PreparedStatement ps = conn.prepareStatement(
                    "insert into students values(?,?,?,?,?)");

            ps.setInt(1, Integer.parseInt(idField.getText()));
            ps.setString(2, nameField.getText());
            ps.setInt(3, Integer.parseInt(ageField.getText()));
            ps.setString(4, emailField.getText());
            ps.setString(5, courseField.getText());

            ps.executeUpdate();
            loadTable();
            clearFields();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    // ================= UPDATE STUDENT =================
    void update() {
        if (!validateFields()) return;

        try {
            PreparedStatement ps = conn.prepareStatement(
                    "update students set name=?,age=?,email=?,course=? where id=?");

            ps.setString(1, nameField.getText());
            ps.setInt(2, Integer.parseInt(ageField.getText()));
            ps.setString(3, emailField.getText());
            ps.setString(4, courseField.getText());
            ps.setInt(5, Integer.parseInt(idField.getText()));

            ps.executeUpdate();
            loadTable();
            clearFields();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    // ================= DELETE STUDENT =================
    void delete() {

        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter ID to delete!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this student?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            PreparedStatement ps = conn.prepareStatement(
                    "delete from students where id=?");

            ps.setInt(1, Integer.parseInt(idField.getText()));
            ps.executeUpdate();

            loadTable();
            clearFields();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    // ================= SEARCH STUDENT =================
    void search() {
        try {
            model.setRowCount(0);

            PreparedStatement ps = conn.prepareStatement(
                    "select * from students where name like ?");

            ps.setString(1, "%" + searchField.getText() + "%");

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getInt(3),
                        rs.getString(4),
                        rs.getString(5)
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    // ================= LOAD TABLE =================
    void loadTable() {
        try {
            model.setRowCount(0);

            ResultSet rs = conn.createStatement()
                    .executeQuery("select * from students");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getInt(3),
                        rs.getString(4),
                        rs.getString(5)
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    // ================= EXPORT CSV =================
    void exportCSV() {
        try {
            FileWriter fw = new FileWriter("students.csv");

            for (int i = 0; i < model.getRowCount(); i++) {
                fw.write(
                        model.getValueAt(i, 0) + "," +
                        model.getValueAt(i, 1) + "," +
                        model.getValueAt(i, 2) + "," +
                        model.getValueAt(i, 3) + "," +
                        model.getValueAt(i, 4) + "\n"
                );
            }

            fw.close();
            JOptionPane.showMessageDialog(this, "Exported CSV");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    // ================= CLEAR FIELDS =================
    void clearFields() {
        idField.setText("");
        nameField.setText("");
        ageField.setText("");
        emailField.setText("");
        courseField.setText("");
        searchField.setText("");
        idField.requestFocus();
    }

    // ================= MAIN METHOD =================
    public static void main(String[] args) {

        String user = JOptionPane.showInputDialog("Enter Username:");
        String pass = JOptionPane.showInputDialog("Enter Password:");

        if ("admin".equals(user) && "1234".equals(pass)) {
            new StudentManagementSystem();
        } else {
            JOptionPane.showMessageDialog(null, "Access Denied");
        }
    }
}