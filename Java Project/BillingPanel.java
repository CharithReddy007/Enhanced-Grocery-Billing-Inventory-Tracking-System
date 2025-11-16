import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class BillingPanel extends JPanel {
    Main parent;
    String operator;

    JTable invTable, cartTable;
    DefaultTableModel invModel, cartModel;
    JTextField searchF, qtyF;
    JLabel subtotalLbl;

    List<CartItem> cart = new ArrayList<>();
    DecimalFormat df = new DecimalFormat("0.00");

    public BillingPanel(Main p, String operator) {
        parent = p;
        this.operator = operator;

        setLayout(new BorderLayout());
        add(top(), BorderLayout.NORTH);
        add(center(), BorderLayout.CENTER);
        add(bottom(), BorderLayout.SOUTH);
    }

    /* ---------------------- TOP BAR ---------------------- */

    JPanel top() {
        JPanel p = new JPanel(new BorderLayout());
        JLabel t = new JLabel("Billing - Operator: " + operator);
        t.setFont(new Font("Arial", Font.BOLD, 16));
        p.add(t, BorderLayout.WEST);

        JButton back = new JButton("Logout");
        back.addActionListener(e -> parent.go("login"));
        p.add(back, BorderLayout.EAST);

        return p;
    }

    /* ---------------------- CENTER SPLIT ---------------------- */

    JSplitPane center() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);

        /* -------- LEFT PANEL (Inventory + Controls) ---------- */
        JPanel left = new JPanel(new BorderLayout());

        invModel = new DefaultTableModel(new Object[]{"ID", "Name", "Price", "Qty"}, 0);
        invTable = new JTable(invModel);

        refreshInventory(parent.store.all());

        left.add(new JScrollPane(invTable), BorderLayout.CENTER);

        /* ---- Controls Panel (Search, Qty, Add-to-Cart) ---- */
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controls.setPreferredSize(new Dimension(200, 55));  // 🔥 keeps controls visible!

        searchF = new JTextField(15);
        qtyF = new JTextField("1", 5);

        JButton search = new JButton("Search");
        JButton showAll = new JButton("Show All");
        JButton add = new JButton("Add to Cart");

        search.addActionListener(e -> doSearch());
        showAll.addActionListener(e -> refreshInventory(parent.store.all()));
        add.addActionListener(e -> addToCart());  // 🔥 IMPORTANT

        controls.add(new JLabel("Search:"));
        controls.add(searchF);
        controls.add(search);
        controls.add(showAll);
        controls.add(new JLabel("Qty:"));
        controls.add(qtyF);
        controls.add(add);

        left.add(controls, BorderLayout.SOUTH);

        /* -------- RIGHT PANEL (Cart + Buttons) ---------- */
        JPanel right = new JPanel(new BorderLayout());

        cartModel = new DefaultTableModel(new Object[]{"ID", "Name", "Price", "Qty", "Total"}, 0);
        cartTable = new JTable(cartModel);

        right.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout());
        JButton rem = new JButton("Remove");
        JButton edit = new JButton("Edit Qty");
        JButton clr = new JButton("Clear Cart");

        rem.addActionListener(e -> removeItem());
        edit.addActionListener(e -> editQty());
        clr.addActionListener(e -> { cart.clear(); refreshCart(); });

        btns.add(rem);
        btns.add(edit);
        btns.add(clr);

        right.add(btns, BorderLayout.SOUTH);

        /* -------- Add Panels to SplitPane -------- */
        split.setLeftComponent(left);
        split.setRightComponent(right);

        split.setDividerLocation(480);
        split.setResizeWeight(0.5);

        return split;
    }

    /* ---------------------- BOTTOM PANEL ---------------------- */

    JPanel bottom() {
        JPanel p = new JPanel(new BorderLayout());

        subtotalLbl = new JLabel("Subtotal: 0.00");
        subtotalLbl.setFont(new Font("Arial", Font.BOLD, 16));

        p.add(subtotalLbl, BorderLayout.WEST);

        JButton bill = new JButton("Generate Bill");
        JButton checkout = new JButton("Checkout (Reduce Stock)");

        bill.addActionListener(e -> showBill());
        checkout.addActionListener(e -> checkoutCart());

        JPanel r = new JPanel();
        r.add(bill);
        r.add(checkout);

        p.add(r, BorderLayout.EAST);

        return p;
    }

    /* ---------------------- INVENTORY LOGIC ---------------------- */

    void refreshInventory(List<Item> items) {
        invModel.setRowCount(0);
        for (Item it : items) {
            invModel.addRow(new Object[]{
                    it.getId(),
                    it.getName(),
                    it.getPrice(),
                    it.getQty()
            });
        }
    }

    void doSearch() {
        String q = searchF.getText().trim();
        if (q.isEmpty()) refreshInventory(parent.store.all());
        else refreshInventory(parent.store.search(q));
    }

    /* ---------------------- CART LOGIC ---------------------- */

    void addToCart() {
        int r = invTable.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select an item.");
            return;
        }

        int id = (int) invModel.getValueAt(r, 0);
        Item it = parent.store.getById(id);

        try {
            int qty = Integer.parseInt(qtyF.getText().trim());
            if (qty <= 0 || qty > it.getQty()) {
                JOptionPane.showMessageDialog(this, "Invalid qty.");
                return;
            }

            for (CartItem ci : cart) {
                if (ci.getItem().getId() == id) {
                    if (ci.getQty() + qty > it.getQty()) {
                        JOptionPane.showMessageDialog(this, "Not enough stock.");
                        return;
                    }
                    ci.setQty(ci.getQty() + qty);
                    refreshCart();
                    return;
                }
            }

            cart.add(new CartItem(it, qty));
            refreshCart();
        }
        catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Enter valid qty.");
        }
    }

    void refreshCart() {
        cartModel.setRowCount(0);
        double subtotal = 0;

        for (CartItem ci : cart) {
            double line = ci.lineTotal();
            subtotal += line;

            cartModel.addRow(new Object[]{
                    ci.getItem().getId(),
                    ci.getItem().getName(),
                    ci.getItem().getPrice(),
                    ci.getQty(),
                    line
            });
        }

        subtotalLbl.setText("Subtotal: " + df.format(subtotal));
    }

    void removeItem() {
        int r = cartTable.getSelectedRow();
        if (r < 0) return;

        int id = (int) cartModel.getValueAt(r, 0);
        cart.removeIf(ci -> ci.getItem().getId() == id);
        refreshCart();
    }

    void editQty() {
        int r = cartTable.getSelectedRow();
        if (r < 0) return;

        int id = (int) cartModel.getValueAt(r, 0);

        for (CartItem ci : cart) {
            if (ci.getItem().getId() == id) {
                String s = JOptionPane.showInputDialog(this, "Enter new qty:", ci.getQty());
                if (s == null) return;

                try {
                    int q = Integer.parseInt(s.trim());
                    if (q <= 0 || q > ci.getItem().getQty()) {
                        JOptionPane.showMessageDialog(this, "Invalid qty.");
                        return;
                    }
                    ci.setQty(q);
                    refreshCart();
                }
                catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Invalid number.");
                }
                return;
            }
        }
    }

    /* ---------------------- BILL ---------------------- */

    void showBill() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart empty.");
            return;
        }

        JTextArea a = new JTextArea(generateBill());
        a.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JOptionPane.showMessageDialog(this,
                new JScrollPane(a),
                "Bill",
                JOptionPane.PLAIN_MESSAGE);
    }

    String generateBill() {
        StringBuilder sb = new StringBuilder();

        sb.append("     SMART GROCERY BILL\n");
        sb.append("Operator: ").append(operator).append("\n");
        sb.append("----------------------------------\n");
        sb.append(String.format("%-4s %-15s %-3s %-7s\n", "ID", "Item", "Qty", "Total"));
        sb.append("----------------------------------\n");

        double subtotal = 0;
        for (CartItem ci : cart) {
            double line = ci.lineTotal();
            subtotal += line;

            sb.append(String.format("%-4d %-15s %-3d %-7.2f\n",
                    ci.getItem().getId(),
                    trim(ci.getItem().getName(), 15),
                    ci.getQty(),
                    line
            ));
        }

        sb.append("----------------------------------\n");
        sb.append("Subtotal: ").append(df.format(subtotal)).append("\n");
        sb.append("----------------------------------\n");
        sb.append("Thank you!\n");

        return sb.toString();
    }

    String trim(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }

    /* ---------------------- CHECKOUT ---------------------- */

    void checkoutCart() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart empty.");
            return;
        }

        for (CartItem ci : cart) {
            if (ci.getQty() > ci.getItem().getQty()) {
                JOptionPane.showMessageDialog(this,
                        "Not enough stock for " + ci.getItem().getName());
                return;
            }
        }

        for (CartItem ci : cart) {
            parent.store.reduceStock(ci.getItem().getId(), ci.getQty());
        }

        showBill();

        cart.clear();
        refreshCart();
        refreshInventory(parent.store.all());
    }
}