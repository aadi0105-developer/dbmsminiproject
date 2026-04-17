package eshop;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.List;

/**
 * ============================================================
 *  FORM 3 – OrderManagementForm.java
 *  E-Shop Mini Project | Java Swing + MySQL
 * ============================================================
 *  • Place order from cart items
 *  • View past orders (customer sees own; admin sees all)
 *  • Admin can update order status
 *  • Cancel pending order
 * ============================================================
 */
public class OrderManagementForm extends JFrame {

    private final int    userId;
    private final String fullName;
    private final String role;

    // Cart data from ProductCatalogForm
    private final List<Integer> cartIds;
    private final List<Double>  cartPrices;
    private final List<Integer> cartQtys;
    private final List<String>  cartNames;

    // ── UI ────────────────────────────────────────────────
    private JTable tblOrders, tblCart;
    private DefaultTableModel orderModel, cartModel;
    private JLabel lblCartTotal, lblStatusMsg;
    private JTextField txtAddress;
    private JComboBox<String> cmbStatus;
    private JButton btnPlaceOrder, btnCancelOrder, btnUpdateStatus, btnBack;

    public OrderManagementForm(int userId, String fullName, String role,
                               List<Integer> cartIds, List<Double> cartPrices,
                               List<Integer> cartQtys, List<String> cartNames) {
        this.userId     = userId;
        this.fullName   = fullName;
        this.role       = role;
        this.cartIds    = cartIds;
        this.cartPrices = cartPrices;
        this.cartQtys   = cartQtys;
        this.cartNames  = cartNames;
        initComponents();
        loadCartTable();
        loadOrders();
        setTitle("E-Shop – Order Management");
        setSize(880, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void initComponents() {
        getContentPane().setBackground(new Color(240, 245, 255));
        setLayout(null);

        // ── Top bar ──
        JPanel topBar = new JPanel(null);
        topBar.setBackground(new Color(25, 42, 86));
        topBar.setBounds(0, 0, 880, 50);
        add(topBar);

        JLabel logo = new JLabel("🛒  E-SHOP – Order Management");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        logo.setForeground(Color.WHITE);
        logo.setBounds(15, 12, 400, 26);
        topBar.add(logo);

        JLabel user = new JLabel("User: " + fullName + " [" + role.toUpperCase() + "]");
        user.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        user.setForeground(new Color(173, 216, 230));
        user.setBounds(430, 17, 250, 18);
        topBar.add(user);

        btnBack = topBtn("◀ Back", new Color(100, 100, 160));
        btnBack.setBounds(780, 10, 85, 30);
        btnBack.addActionListener(e -> {
            dispose();
            new ProductCatalogForm(userId, fullName, role).setVisible(true);
        });
        topBar.add(btnBack);

        // ══════════════════════════════════════════════════
        // LEFT PANEL – Cart Summary
        // ══════════════════════════════════════════════════
        JLabel lblCartHead = sectionLabel("🛒  Current Cart");
        lblCartHead.setBounds(15, 58, 250, 22);
        add(lblCartHead);

        String[] cartCols = {"Product", "Qty", "Unit Price", "Subtotal"};
        cartModel = new DefaultTableModel(cartCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCart = new JTable(cartModel);
        styleTable(tblCart);
        JScrollPane cartScroll = new JScrollPane(tblCart);
        cartScroll.setBounds(15, 82, 400, 160);
        add(cartScroll);

        lblCartTotal = new JLabel("Cart Total: ₹0.00");
        lblCartTotal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCartTotal.setForeground(new Color(25, 42, 86));
        lblCartTotal.setBounds(15, 248, 250, 22);
        add(lblCartTotal);

        // ── Shipping address ──
        JLabel lblAddr = new JLabel("Shipping Address:");
        lblAddr.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblAddr.setBounds(15, 278, 130, 22);
        add(lblAddr);

        txtAddress = new JTextField("Enter full delivery address");
        txtAddress.setBounds(150, 278, 265, 26);
        add(txtAddress);

        // ── Place Order button ──
        btnPlaceOrder = actionBtn("✔ Place Order", new Color(34, 139, 34));
        btnPlaceOrder.setBounds(15, 316, 150, 35);
        btnPlaceOrder.addActionListener(e -> placeOrder());
        add(btnPlaceOrder);

        // ── Status message ──
        lblStatusMsg = new JLabel("");
        lblStatusMsg.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblStatusMsg.setForeground(new Color(0, 128, 0));
        lblStatusMsg.setBounds(175, 316, 250, 35);
        add(lblStatusMsg);

        // ══════════════════════════════════════════════════
        // RIGHT / BOTTOM PANEL – Order History
        // ══════════════════════════════════════════════════
        JLabel lblOrders = sectionLabel("📦  Order History" + (role.equals("admin") ? "  (All Users)" : ""));
        lblOrders.setBounds(15, 365, 400, 22);
        add(lblOrders);

        String[] ordCols = {"Order ID", "Date", "Items", "Total (₹)", "Status", "Address"};
        orderModel = new DefaultTableModel(ordCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblOrders = new JTable(orderModel);
        styleTable(tblOrders);
        int[] ow = {70, 130, 50, 80, 100, 250};
        for (int i = 0; i < ow.length; i++)
            tblOrders.getColumnModel().getColumn(i).setPreferredWidth(ow[i]);
        JScrollPane ordScroll = new JScrollPane(tblOrders);
        ordScroll.setBounds(15, 390, 845, 155);
        add(ordScroll);

        // ── Cancel Order ──
        btnCancelOrder = actionBtn("✖ Cancel Order", new Color(200, 50, 50));
        btnCancelOrder.setBounds(15, 553, 145, 34);
        btnCancelOrder.addActionListener(e -> cancelOrder());
        add(btnCancelOrder);

        // ── Admin: Update Status ──
        if ("admin".equals(role)) {
            JLabel lblSt = new JLabel("New Status:");
            lblSt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblSt.setBounds(175, 555, 85, 28);
            add(lblSt);

            String[] statuses = {"Pending","Processing","Shipped","Delivered","Cancelled"};
            cmbStatus = new JComboBox<>(statuses);
            cmbStatus.setBounds(265, 555, 130, 28);
            add(cmbStatus);

            btnUpdateStatus = actionBtn("↻ Update Status", new Color(255, 140, 0));
            btnUpdateStatus.setBounds(405, 553, 150, 34);
            btnUpdateStatus.addActionListener(e -> updateOrderStatus());
            add(btnUpdateStatus);
        }
    }

    // ── Populate cart table ───────────────────────────────
    private void loadCartTable() {
        cartModel.setRowCount(0);
        double total = 0;
        for (int i = 0; i < cartIds.size(); i++) {
            double sub = cartPrices.get(i) * cartQtys.get(i);
            total += sub;
            cartModel.addRow(new Object[]{
                cartNames.get(i),
                cartQtys.get(i),
                String.format("%.2f", cartPrices.get(i)),
                String.format("%.2f", sub)
            });
        }
        lblCartTotal.setText(String.format("Cart Total: ₹%.2f", total));
    }

    // ── Load order history ────────────────────────────────
    void loadOrders() {
        orderModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getConnection();
            String sql = role.equals("admin")
                ? "SELECT o.order_id, o.order_date, COUNT(oi.item_id) AS items, " +
                  "o.total_amount, o.status, o.shipping_addr " +
                  "FROM orders o LEFT JOIN order_items oi ON o.order_id = oi.order_id " +
                  "GROUP BY o.order_id ORDER BY o.order_date DESC"
                : "SELECT o.order_id, o.order_date, COUNT(oi.item_id) AS items, " +
                  "o.total_amount, o.status, o.shipping_addr " +
                  "FROM orders o LEFT JOIN order_items oi ON o.order_id = oi.order_id " +
                  "WHERE o.user_id = ? GROUP BY o.order_id ORDER BY o.order_date DESC";

            PreparedStatement ps = conn.prepareStatement(sql);
            if (!role.equals("admin")) ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                orderModel.addRow(new Object[]{
                    rs.getInt("order_id"),
                    rs.getString("order_date"),
                    rs.getInt("items"),
                    String.format("%.2f", rs.getDouble("total_amount")),
                    rs.getString("status"),
                    rs.getString("shipping_addr")
                });
            }
            rs.close(); ps.close();
        } catch (SQLException e) { showError(e.getMessage()); }
    }

    // ── Place order from cart ─────────────────────────────
    private void placeOrder() {
        if (cartIds.isEmpty()) {
            lblStatusMsg.setForeground(Color.RED);
            lblStatusMsg.setText("Cart is empty!");
            return;
        }
        String addr = txtAddress.getText().trim();
        if (addr.isEmpty() || addr.equals("Enter full delivery address")) {
            JOptionPane.showMessageDialog(this, "Please enter a shipping address.");
            return;
        }

        double total = 0;
        for (int i = 0; i < cartPrices.size(); i++)
            total += cartPrices.get(i) * cartQtys.get(i);

        try {
            Connection conn = DBConnection.getConnection();
            conn.setAutoCommit(false);  // Transaction start

            // Insert order
            PreparedStatement psOrd = conn.prepareStatement(
                "INSERT INTO orders (user_id, total_amount, status, shipping_addr) VALUES (?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            psOrd.setInt(1, userId);
            psOrd.setDouble(2, total);
            psOrd.setString(3, "Pending");
            psOrd.setString(4, addr);
            psOrd.executeUpdate();

            ResultSet keys = psOrd.getGeneratedKeys();
            keys.next();
            int newOrderId = keys.getInt(1);

            // Insert order items + reduce stock
            PreparedStatement psItem = conn.prepareStatement(
                "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?,?,?,?)");
            PreparedStatement psStock = conn.prepareStatement(
                "UPDATE products SET stock_qty = stock_qty - ? WHERE product_id = ?");

            for (int i = 0; i < cartIds.size(); i++) {
                psItem.setInt(1, newOrderId);
                psItem.setInt(2, cartIds.get(i));
                psItem.setInt(3, cartQtys.get(i));
                psItem.setDouble(4, cartPrices.get(i));
                psItem.addBatch();

                psStock.setInt(1, cartQtys.get(i));
                psStock.setInt(2, cartIds.get(i));
                psStock.addBatch();
            }
            psItem.executeBatch();
            psStock.executeBatch();
            conn.commit();
            conn.setAutoCommit(true);

            // Clear cart
            cartIds.clear(); cartPrices.clear(); cartQtys.clear(); cartNames.clear();
            loadCartTable();
            loadOrders();
            lblStatusMsg.setForeground(new Color(0, 128, 0));
            lblStatusMsg.setText("✔ Order #" + newOrderId + " placed!");
            psOrd.close(); psItem.close(); psStock.close();

        } catch (SQLException e) {
            try { DBConnection.getConnection().rollback(); } catch (Exception ignored) {}
            showError(e.getMessage());
        }
    }

    // ── Cancel order ──────────────────────────────────────
    private void cancelOrder() {
        int row = tblOrders.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an order to cancel."); return; }
        String status = orderModel.getValueAt(row, 4).toString();
        if (!status.equals("Pending")) {
            JOptionPane.showMessageDialog(this, "Only 'Pending' orders can be cancelled.");
            return;
        }
        int ordId = (int) orderModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Cancel Order #" + ordId + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement("UPDATE orders SET status='Cancelled' WHERE order_id=?");
            ps.setInt(1, ordId);
            ps.executeUpdate(); ps.close();
            loadOrders();
            JOptionPane.showMessageDialog(this, "✔  Order #" + ordId + " cancelled.");
        } catch (SQLException e) { showError(e.getMessage()); }
    }

    // ── Admin: Update order status ────────────────────────
    private void updateOrderStatus() {
        int row = tblOrders.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an order."); return; }
        int    ordId     = (int) orderModel.getValueAt(row, 0);
        String newStatus = (String) cmbStatus.getSelectedItem();
        try {
            PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement("UPDATE orders SET status=? WHERE order_id=?");
            ps.setString(1, newStatus);
            ps.setInt(2, ordId);
            ps.executeUpdate(); ps.close();
            loadOrders();
            JOptionPane.showMessageDialog(this, "✔  Order #" + ordId + " → " + newStatus);
        } catch (SQLException e) { showError(e.getMessage()); }
    }

    // ── Helpers ───────────────────────────────────────────
    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(new Color(25, 42, 86));
        return l;
    }

    private void styleTable(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setRowHeight(22);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.getTableHeader().setBackground(new Color(25, 42, 86));
        t.getTableHeader().setForeground(Color.WHITE);
        t.setSelectionBackground(new Color(173, 216, 230));
        t.setGridColor(new Color(220, 225, 240));
    }

    private JButton topBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 11));
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton actionBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, "Error: " + msg, "DB Error", JOptionPane.ERROR_MESSAGE);
    }
}
