package eshop;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * ============================================================
 *  FORM 4 – RegistrationForm.java
 *  E-Shop Mini Project | Java Swing + MySQL
 * ============================================================
 *  New customer registration form.
 *  Validates all fields, checks duplicate username/email,
 *  inserts new user into MySQL users table.
 *  On success → returns to LoginForm.
 * ============================================================
 */
public class RegistrationForm extends JFrame {

    // ── UI Components ──────────────────────────────────────
    private JTextField  txtFullName, txtUsername, txtEmail;
    private JPasswordField txtPassword, txtConfirmPass;
    private JCheckBox   chkShowPass;
    private JLabel      lblStatus;
    private JButton     btnRegister, btnClear, btnBack;

    // ── Constructor ────────────────────────────────────────
    public RegistrationForm() {
        initComponents();
        setTitle("E-Shop – New User Registration");
        setSize(460, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    // ── Build UI ───────────────────────────────────────────
    private void initComponents() {
        getContentPane().setBackground(new Color(25, 42, 86));
        setLayout(null);

        // ── Top banner ──
        JPanel banner = new JPanel(null);
        banner.setBackground(new Color(15, 30, 70));
        banner.setBounds(0, 0, 460, 60);
        add(banner);

        JLabel logo = new JLabel("🛒  E-SHOP", SwingConstants.LEFT);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        logo.setBounds(15, 15, 160, 30);
        banner.add(logo);

        JLabel tagline = new JLabel("Create Your Account", SwingConstants.RIGHT);
        tagline.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        tagline.setForeground(new Color(173, 216, 230));
        tagline.setBounds(200, 20, 245, 22);
        banner.add(tagline);

        // ── Title ──
        JLabel lblTitle = new JLabel("USER REGISTRATION", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitle.setForeground(new Color(100, 180, 255));
        lblTitle.setBounds(60, 70, 340, 28);
        add(lblTitle);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(100, 149, 237));
        sep.setBounds(40, 102, 380, 2);
        add(sep);

        // ── Full Name ──
        addLabel("Full Name:", 120);
        txtFullName = new JTextField();
        styleField(txtFullName);
        txtFullName.setBounds(170, 118, 220, 30);
        add(txtFullName);

        // ── Username ──
        addLabel("Username:", 163);
        txtUsername = new JTextField();
        styleField(txtUsername);
        txtUsername.setBounds(170, 160, 220, 30);
        add(txtUsername);

        // ── Email ──
        addLabel("Email:", 206);
        txtEmail = new JTextField();
        styleField(txtEmail);
        txtEmail.setBounds(170, 202, 220, 30);
        add(txtEmail);

        // ── Password ──
        addLabel("Password:", 248);
        txtPassword = new JPasswordField();
        styleField(txtPassword);
        txtPassword.setBounds(170, 245, 220, 30);
        add(txtPassword);

        // ── Confirm Password ──
        addLabel("Confirm Pass:", 292);
        txtConfirmPass = new JPasswordField();
        styleField(txtConfirmPass);
        txtConfirmPass.setBounds(170, 288, 220, 30);
        add(txtConfirmPass);

        // ── Show Password checkbox ──
        chkShowPass = new JCheckBox("Show Passwords");
        chkShowPass.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        chkShowPass.setForeground(new Color(173, 216, 230));
        chkShowPass.setBackground(new Color(25, 42, 86));
        chkShowPass.setBounds(170, 323, 160, 22);
        chkShowPass.addActionListener(e -> {
            char echo = chkShowPass.isSelected() ? (char) 0 : '●';
            txtPassword.setEchoChar(echo);
            txtConfirmPass.setEchoChar(echo);
        });
        add(chkShowPass);

        // ── Status label ──
        lblStatus = new JLabel("", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblStatus.setForeground(Color.YELLOW);
        lblStatus.setBounds(30, 352, 400, 22);
        add(lblStatus);

        // ── Buttons ──
        btnRegister = makeButton("✔  Register", new Color(34, 139, 34));
        btnRegister.setBounds(40, 385, 130, 38);
        btnRegister.addActionListener(e -> doRegister());
        add(btnRegister);

        btnClear = makeButton("Clear", new Color(100, 100, 140));
        btnClear.setBounds(185, 385, 100, 38);
        btnClear.addActionListener(e -> clearFields());
        add(btnClear);

        btnBack = makeButton("◀ Back to Login", new Color(200, 80, 50));
        btnBack.setBounds(295, 385, 130, 38);
        btnBack.addActionListener(e -> {
            dispose();
            new LoginForm().setVisible(true);
        });
        add(btnBack);

        // ── Footer ──
        JLabel footer = new JLabel("Mini Project | Java + MySQL  |  E-Shop", SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footer.setForeground(new Color(120, 130, 160));
        footer.setBounds(40, 458, 380, 18);
        add(footer);
    }

    // ── Register Logic ─────────────────────────────────────
    private void doRegister() {
        String fullName  = txtFullName.getText().trim();
        String username  = txtUsername.getText().trim();
        String email     = txtEmail.getText().trim();
        String password  = new String(txtPassword.getPassword()).trim();
        String confirmPw = new String(txtConfirmPass.getPassword()).trim();

        // ── Validation ──
        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showStatus("⚠  All fields are required.", Color.YELLOW);
            return;
        }
        if (username.length() < 4) {
            showStatus("⚠  Username must be at least 4 characters.", Color.YELLOW);
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            showStatus("⚠  Please enter a valid email address.", Color.YELLOW);
            return;
        }
        if (password.length() < 6) {
            showStatus("⚠  Password must be at least 6 characters.", Color.YELLOW);
            return;
        }
        if (!password.equals(confirmPw)) {
            showStatus("⚠  Passwords do not match.", Color.ORANGE);
            return;
        }

        try {
            Connection conn = DBConnection.getConnection();

            // ── Check duplicate username ──
            PreparedStatement chkUser = conn.prepareStatement(
                "SELECT user_id FROM users WHERE username = ?");
            chkUser.setString(1, username);
            ResultSet rs1 = chkUser.executeQuery();
            if (rs1.next()) {
                showStatus("✘  Username already taken. Choose another.", Color.ORANGE);
                rs1.close(); chkUser.close();
                return;
            }
            rs1.close(); chkUser.close();

            // ── Check duplicate email ──
            PreparedStatement chkEmail = conn.prepareStatement(
                "SELECT user_id FROM users WHERE email = ?");
            chkEmail.setString(1, email);
            ResultSet rs2 = chkEmail.executeQuery();
            if (rs2.next()) {
                showStatus("✘  Email already registered.", Color.ORANGE);
                rs2.close(); chkEmail.close();
                return;
            }
            rs2.close(); chkEmail.close();

            // ── Insert new user ──
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (username, password, email, full_name, role) " +
                "VALUES (?, ?, ?, ?, 'customer')");
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, email);
            ps.setString(4, fullName);
            ps.executeUpdate();
            ps.close();

            // ── Success ──
            showStatus("✔  Registration successful! Redirecting to login...", Color.GREEN);
            btnRegister.setEnabled(false);

            Timer timer = new Timer(1500, ev -> {
                dispose();
                new LoginForm().setVisible(true);
            });
            timer.setRepeats(false);
            timer.start();

        } catch (SQLException ex) {
            showStatus("DB Error: " + ex.getMessage(), Color.RED);
        }
    }

    // ── Clear all fields ───────────────────────────────────
    private void clearFields() {
        txtFullName.setText("");
        txtUsername.setText("");
        txtEmail.setText("");
        txtPassword.setText("");
        txtConfirmPass.setText("");
        lblStatus.setText("");
        btnRegister.setEnabled(true);
        txtFullName.requestFocus();
    }

    // ── Helpers ────────────────────────────────────────────
    private void addLabel(String text, int y) {
        JLabel l = new JLabel(text, SwingConstants.RIGHT);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(new Color(200, 220, 255));
        l.setBounds(40, y, 120, 28);
        add(l);
    }

    private void styleField(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBackground(new Color(45, 62, 106));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 149, 237)),
            BorderFactory.createEmptyBorder(2, 6, 2, 6)));
    }

    private JButton makeButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void showStatus(String msg, Color color) {
        lblStatus.setForeground(color);
        lblStatus.setText(msg);
    }

    // ── Main (standalone test) ─────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RegistrationForm().setVisible(true));
    }
}
