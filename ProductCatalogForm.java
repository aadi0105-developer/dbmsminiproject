package eshop;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * ============================================================
 *  FORM 2 – ProductCatalogForm.java
 *  E-Shop Mini Project | Java Swing + MySQL
 * ============================================================
 *  Displays product catalog with:
 *   • Search / filter by category
 *   • Add to Cart (stored in session list)
 *   • Admin: Add / Edit / Delete product
 *   • Navigate to Order Management form
 * ============================================================
 */
public class ProductCatalogForm extends JFrame {

    // Session info passed from LoginForm
    private final int    userId;
    private final String fullName;
    private final String role;

    // Cart: simple parallel arrays for this session
    private final java.util.List<Integer>  cartProductIds  = new java.util.ArrayList<>();
    private final java.util.List<String>   cartNames       = new java.util.ArrayList<>();
    private final java.util.List<Double>   cartPrices      = new java.util.ArrayList<>();
    private final java.util.List<Integer>  cartQtys        = new java.util.ArrayList<>();

    // ── UI ────────────────────────────────────────────────
    private JLabel lblWelcome, lblCart;
    private JTextField txtSearch;
    private JComboBox<String> cmbCategory;
    private JTable tblProducts;
    private DefaultTableModel tblModel;
    private JButton btnSearch, btnAddCart, btnViewOrders, btnLogout;
    private JButton btnAddProduct, btnEditProduct, btnDeleteProduct;  // admin only

    public ProductCatalogForm(int userId, String fullName, String role) {
        this.userId   = userId;
        this.fullName = fullName;
        this.role     = role;
        initComponents();
        loadCategories();
        loadProducts(null, 0);
        setTitle("E-Shop – Product Catalog");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
    }

    private void initComponents() {
        getContentPane().setBackground(new Color(240, 245, 255));
        setLayout(null);

        // ── Top bar ──
        JPanel topBar = new JPanel(null);
        topBar.setBackground(new Color(25, 42, 86));
        topBar.setBounds(0, 0, 860, 55);
        add(topBar);

        JLabel logo = new JLabel("🛒  E-SHOP");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        logo.setBounds(15, 12, 160, 30);
        topBar.add(logo);

        lblWelcome = new JLabel("Hello, " + fullName + "  [" + role.toUpperCase() + "]");
        lblWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblWelcome.setForeground(new Color(173, 216, 230));
        lblWelcome.setBounds(200, 18, 320, 20);
        topBar.add(lblWelcome);

        btnLogout = topBtn("Logout", new Color(200, 50, 50));
        btnLogout.setBounds(750, 12, 90, 30);
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginForm().setVisible(true);
        });
        topBar.add(btnLogout);

        // ── Search row ──
        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSearch.setBounds(15, 68, 60, 25);
        add(lblSearch);

        txtSearch = new JTextField();
        txtSearch.setBounds(75, 68, 200, 28);
        add(txtSearch);

        JLabel lblCat = new JLabel("Category:");
        lblCat.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblCat.setBounds(285, 68, 75, 25);
        add(lblCat);

        cmbCategory = new JComboBox<>();
        cmbCategory.setBounds(360, 68, 160, 28);
        add(cmbCategory);

        btnSearch = new JButton("🔍 Search");
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSearch.setBackground(new Color(30, 144, 255));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFocusPainted(false);
        btnSearch.setBorderPainted(false);
        btnSearch.setBounds(535, 68, 110, 28);
        btnSearch.addActionListener(e -> {
            String keyword    = txtSearch.getText().trim();
            int    categoryId = cmbCategory.getSelectedIndex(); // 0 = All
            loadProducts(keyword.isEmpty() ? null : keyword, categoryId);
        });
        add(btnSearch);

        // ── Product table ──
        String[] cols = {"ID", "Product Name", "Category", "Price (₹)", "Stock"};
        tblModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblProducts = new JTable(tblModel);
        tblProducts.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblProducts.setRowHeight(24);
        tblProducts.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblProducts.getTableHeader().setBackground(new Color(25, 42, 86));
        tblProducts.getTableHeader().setForeground(Color.WHITE);
        tblProducts.setSelectionBackground(new Color(173, 216, 230));
        tblProducts.setGridColor(new Color(220, 225, 240));

        // Column widths
        int[] widths = {40, 220, 120, 90, 70};
        for (int i = 0; i < widths.length; i++)
            tblProducts.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(tblProducts);
        scroll.setBounds(15, 105, 830, 320);
        add(scroll);

        // ── Cart label ──
        lblCart = new JLabel("Cart: 0 items  |  Total: ₹0.00");
        lblCart.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCart.setForeground(new Color(25, 42, 86));
        lblCart.setBounds(15, 435, 350, 25);
        add(lblCart);

        // ── Bottom buttons ──
        btnAddCart = actionBtn("➕ Add to Cart", new Color(34, 139, 34));
        btnAddCart.setBounds(15, 530, 140, 35);
        btnAddCart.addActionListener(e -> addToCart());
        add(btnAddCart);

        btnViewOrders = actionBtn("📦 My Orders", new Color(25, 42, 86));
        btnViewOrders.setBounds(165, 530, 140, 35);
        btnViewOrders.addActionListener(e -> {
            new OrderManagementForm(userId, fullName, role, cartProductIds, cartPrices, cartQtys, cartNames)
                    .setVisible(true);
            dispose();
        });
        add(btnViewOrders);

        // Admin-only controls
        if ("admin".equals(role)) {
            btnAddProduct = actionBtn("＋ Add Product", new Color(70, 130, 180));
            btnAddProduct.setBounds(360, 465, 140, 35);
            btnAddProduct.addActionListener(e -> showProductDialog(false));
            add(btnAddProduct);

            btnEditProduct = actionBtn("✏ Edit Product", new Color(255, 140, 0));
            btnEditProduct.setBounds(510, 465, 140, 35);
            btnEditProduct.addActionListener(e -> showProductDialog(true));
            add(btnEditProduct);

            btnDeleteProduct = actionBtn("🗑 Delete", new Color(200, 50, 50));
            btnDeleteProduct.setBounds(660, 465, 100, 35);
            btnDeleteProduct.addActionListener(e -> deleteProduct());
            add(btnDeleteProduct);
        }
    }

    // ── Load categories into combo ─────────────────────────
    private void loadCategories() {
        cmbCategory.addItem("All Categories");
        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement()
                    .executeQuery("SELECT category_id, category_name FROM categories ORDER BY category_name");
            while (rs.next())
                cmbCategory.addItem(rs.getString("category_name"));
            rs.close();
        } catch (SQLException e) { showError(e.getMessage()); }
    }

    // ── Load / refresh product table ──────────────────────
    void loadProducts(String keyword, int categoryIndex) {
        tblModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getConnection();
            StringBuilder sql = new StringBuilder(
                "SELECT p.product_id, p.product_name, c.category_name, p.price, p.stock_qty " +
                "FROM products p LEFT JOIN categories c ON p.category_id = c.category_id WHERE 1=1");

            if (keyword != null && !keyword.isEmpty())
                sql.append(" AND p.product_name LIKE ?");
            if (categoryIndex > 0)   // 0 = "All Categories"
                sql.append(" AND c.category_name = ?");
            sql.append(" ORDER BY p.product_name");

            PreparedStatement ps = conn.prepareStatement(sql.toString());
            int idx = 1;
            if (keyword != null && !keyword.isEmpty())
                ps.setString(idx++, "%" + keyword + "%");
            if (categoryIndex > 0)
                ps.setString(idx, (String) cmbCategory.getItemAt(categoryIndex));

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tblModel.addRow(new Object[]{
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getString("category_name"),
                    String.format("%.2f", rs.getDouble("price")),
                    rs.getInt("stock_qty")
                });
            }
            rs.close(); ps.close();
        } catch (SQLException e) { showError(e.getMessage()); }
    }

    // ── Add selected product to cart ──────────────────────
    private void addToCart() {
        int row = tblProducts.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a product."); return; }

        int    pid   = (int) tblModel.getValueAt(row, 0);
        String name  = (String) tblModel.getValueAt(row, 1);
        double price = Double.parseDouble(tblModel.getValueAt(row, 3).toString());

        String qtyStr = JOptionPane.showInputDialog(this, "Quantity for "" + name + "":", "1");
        if (qtyStr == null || qtyStr.trim().isEmpty()) return;
        int qty;
        try { qty = Integer.parseInt(qtyStr.trim()); }
        catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Invalid quantity."); return; }
        if (qty <= 0) return;

        cartProductIds.add(pid);
        cartNames.add(name);
        cartPrices.add(price);
        cartQtys.add(qty);
        updateCartLabel();
        JOptionPane.showMessageDialog(this, "✔  Added "" + name + "" × " + qty + " to cart.");
    }

    private void updateCartLabel() {
        int    items = cartQtys.stream().mapToInt(i -> i).sum();
        double total = 0;
        for (int i = 0; i < cartPrices.size(); i++)
            total += cartPrices.get(i) * cartQtys.get(i);
        lblCart.setText(String.format("Cart: %d items  |  Total: ₹%.2f", items, total));
    }

    // ── Admin: Add / Edit product dialog ──────────────────
    private void showProductDialog(boolean isEdit) {
        int pid = -1;
        String currentName = "", currentDesc = "", currentPrice = "", currentStock = "";
        if (isEdit) {
            int row = tblProducts.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a product to edit."); return; }
            pid          = (int) tblModel.getValueAt(row, 0);
            currentName  = (String) tblModel.getValueAt(row, 1);
            currentPrice = tblModel.getValueAt(row, 3).toString();
            currentStock = tblModel.getValueAt(row, 4).toString();
        }

        JTextField tfName  = new JTextField(currentName);
        JTextField tfDesc  = new JTextField(currentDesc);
        JTextField tfPrice = new JTextField(currentPrice);
        JTextField tfStock = new JTextField(currentStock);
        JTextField tfCatId = new JTextField("1");

        Object[] fields = {"Product Name:", tfName, "Description:", tfDesc,
                           "Price (₹):", tfPrice, "Stock Qty:", tfStock, "Category ID:", tfCatId};

        int res = JOptionPane.showConfirmDialog(this, fields,
                  isEdit ? "Edit Product" : "Add New Product", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps;
            if (isEdit) {
                ps = conn.prepareStatement(
                    "UPDATE products SET product_name=?, description=?, price=?, stock_qty=?, category_id=? WHERE product_id=?");
                ps.setString(1, tfName.getText());
                ps.setString(2, tfDesc.getText());
                ps.setDouble(3, Double.parseDouble(tfPrice.getText()));
                ps.setInt(4, Integer.parseInt(tfStock.getText()));
                ps.setInt(5, Integer.parseInt(tfCatId.getText()));
                ps.setInt(6, pid);
            } else {
                ps = conn.prepareStatement(
                    "INSERT INTO products (product_name,description,price,stock_qty,category_id) VALUES(?,?,?,?,?)");
                ps.setString(1, tfName.getText());
                ps.setString(2, tfDesc.getText());
                ps.setDouble(3, Double.parseDouble(tfPrice.getText()));
                ps.setInt(4, Integer.parseInt(tfStock.getText()));
                ps.setInt(5, Integer.parseInt(tfCatId.getText()));
            }
            ps.executeUpdate();
            ps.close();
            JOptionPane.showMessageDialog(this, "✔  Product saved successfully.");
            loadProducts(null, 0);
        } catch (Exception e) { showError(e.getMessage()); }
    }

    // ── Admin: Delete product ─────────────────────────────
    private void deleteProduct() {
        int row = tblProducts.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a product to delete."); return; }
        int pid  = (int) tblModel.getValueAt(row, 0);
        String n = (String) tblModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete "" + n + ""?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            PreparedStatement ps = DBConnection.getConnection()
                    .prepareStatement("DELETE FROM products WHERE product_id=?");
            ps.setInt(1, pid);
            ps.executeUpdate(); ps.close();
            JOptionPane.showMessageDialog(this, "✔  Product deleted.");
            loadProducts(null, 0);
        } catch (SQLException e) { showError(e.getMessage()); }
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
