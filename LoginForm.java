package eshop;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * ============================================================
 *  FORM 1 – LoginForm.java  (UPDATED)
 *  E-Shop Mini Project | Java Swing + MySQL
 * ============================================================
 *  Added: "New User? Register Here" button
 *  Links to RegistrationForm (Form 4)
 * ============================================================
 */
public class LoginForm extends JFrame {

    private JLabel  lblTitle, lblUsername, lblPassword, lblStatus;
    private JTextField  txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnClear, btnExit, btnRegister;
    private JCheckBox chkShowPass;

    public LoginForm() {
        initComponents();
        setTitle("E-Shop – Login");
        setSize(420, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void initComponents() {
        getContentPane().setBackground(new Color(25, 42, 86));
        setLayout(null);

        // ── Title ──
        lblTitle = new JLabel("🛒  E-SHOP LOGIN", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(60, 20, 300, 40);
        add(lblTitle);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(100, 149, 237));
        sep.setBounds(40, 65, 340, 2);
        add(sep);

        // ── Username ──
        lblUsername = makeLabel("Username:");
        lblUsername.setBounds(60, 90, 100, 25);
        add(lblUsername);

        txtUsername = new JTextField();
        styleField(txtUsername);
        txtUsername.setBounds(170, 90, 190, 30);
        add(txtUsername);

        // ── Password ──
        lblPassword = makeLabel("Password:");
        lblPassword.setBounds(60, 140, 100, 25);
        add(lblPassword);

        txtPassword = new JPasswordField();
        styleField(txtPassword);
        txtPassword.setBounds(170, 140, 190, 30);
        add(txtPassword);

        // ── Show Password ──
        chkShowPass = new JCheckBox("Show Password");
        chkShowPass.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        chkShowPass.setForeground(new Color(173, 216, 230));
        chkShowPass.setBackground(new Color(25, 42, 86));
        chkShowPass.setBounds(170, 175, 150, 22);
        chkShowPass.addActionListener(e -> {
            if (chkShowPass.isSelected())
                txtPassword.setEchoChar((char) 0);
            else
                txtPassword.setEchoChar('●');
        });
        add(chkShowPass);

        // ── Status label ──
        lblStatus = new JLabel("", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblStatus.setForeground(Color.YELLOW);
        lblStatus.setBounds(40, 205, 340, 22);
        add(lblStatus);

        // ── Login / Clear / Exit buttons ──
        btnLogin = makeButton("Login", new Color(30, 144, 255));
        btnLogin.setBounds(40, 240, 100, 35);
        btnLogin.addActionListener(e -> doLogin());
        add(btnLogin);

        btnClear = makeButton("Clear", new Color(100, 100, 130));
        btnClear.setBounds(155, 240, 100, 35);
        btnClear.addActionListener(e -> {
            txtUsername.setText("");
            txtPassword.setText("");
            lblStatus.setText("");
            txtUsername.requestFocus();
        });
        add(btnClear);

        btnExit = makeButton("Exit", new Color(200, 50, 50));
        btnExit.setBounds(268, 240, 85, 35);
        btnExit.addActionListener(e -> System.exit(0));
        add(btnExit);

        // ── Separator ──
        JSeparator sep2 = new JSeparator();
        sep2.setForeground(new Color(60, 80, 120));
        sep2.setBounds(40, 292, 340, 2);
        add(sep2);

        // ── Register button (NEW) ──
        JLabel lblNewUser = new JLabel("New User?", SwingConstants.CENTER);
        lblNewUser.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblNewUser.setForeground(new Color(173, 216, 230));
        lblNewUser.setBounds(40, 302, 100, 25);
        add(lblNewUser);

        btnRegister = makeButton("📝  Register Here", new Color(0, 150, 136));
        btnRegister.setBounds(145, 300, 170, 35);
        btnRegister.addActionListener(e -> {
            dispose();
            new RegistrationForm().setVisible(true);
        });
        add(btnRegister);

        // ── Footer ──
        JLabel footer = new JLabel("Mini Project | Java + MySQL", SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footer.setForeground(new Color(130, 130, 160));
        footer.setBounds(40, 370, 340, 18);
        add(footer);

        // Enter key submits
        txtPassword.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin();
            }
        });
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("⚠  Please enter username and password.");
            return;
        }

        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT user_id, full_name, role FROM users " +
                         "WHERE username = ? AND password = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int    userId   = rs.getInt("user_id");
                String fullName = rs.getString("full_name");
                String role     = rs.getString("role");

                lblStatus.setForeground(Color.GREEN);
                lblStatus.setText("✔  Welcome, " + fullName + "!");

                Timer timer = new Timer(800, ev -> {
                    this.dispose();
                    new ProductCatalogForm(userId, fullName, role).setVisible(true);
                });
                timer.setRepeats(false);
                timer.start();

            } else {
                lblStatus.setForeground(Color.YELLOW);
                lblStatus.setText("✘  Invalid username or password.");
            }
            rs.close(); ps.close();

        } catch (SQLException ex) {
            lblStatus.setForeground(Color.ORANGE);
            lblStatus.setText("DB Error: " + ex.getMessage());
        }
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(new Color(200, 220, 255));
        return l;
    }

    private void styleField(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBackground(new Color(45, 62, 106));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setBorder(BorderFactory.createLineBorder(new Color(100, 149, 237)));
    }

    private JButton makeButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
