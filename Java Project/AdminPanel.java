import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminPanel extends JPanel {
    Main parent;
    JTable table;
    DefaultTableModel model;
    JTextField nameF, priceF, qtyF, searchF;

    public AdminPanel(Main p) {
        parent = p;
        setLayout(new BorderLayout());

        add(top(),BorderLayout.NORTH);
        add(center(),BorderLayout.CENTER);
        add(bottom(),BorderLayout.SOUTH);
    }

    JPanel top() {
        JPanel p = new JPanel(new BorderLayout());
        JLabel L = new JLabel("Admin Panel - Inventory Manager");
        L.setFont(new Font("Arial",Font.BOLD,16));
        p.add(L,BorderLayout.WEST);

        JButton back = new JButton("Logout");
        back.addActionListener(e -> parent.go("login"));
        p.add(back,BorderLayout.EAST);

        return p;
    }

    JPanel center() {
        JPanel p = new JPanel(new BorderLayout());
        model = new DefaultTableModel(new Object[]{"ID","Name","Price","Qty"},0);
        table = new JTable(model);

        refresh(parent.store.all());
        p.add(new JScrollPane(table),BorderLayout.CENTER);

        JPanel form = new JPanel();

        nameF = new JTextField(10);
        priceF = new JTextField(5);
        qtyF = new JTextField(5);

        JButton add = new JButton("Add");
        JButton upd = new JButton("Update");
        JButton del = new JButton("Delete");

        form.add(new JLabel("Name:")); form.add(nameF);
        form.add(new JLabel("Price:")); form.add(priceF);
        form.add(new JLabel("Qty:")); form.add(qtyF);
        form.add(add); form.add(upd); form.add(del);

        add.addActionListener(e->addItem());
        upd.addActionListener(e->updateItem());
        del.addActionListener(e->deleteItem());

        p.add(form,BorderLayout.SOUTH);
        return p;
    }

    JPanel bottom() {
        JPanel p = new JPanel();
        searchF = new JTextField(15);
        JButton search = new JButton("Search");
        JButton all = new JButton("Show All");

        search.addActionListener(e -> refresh(parent.store.search(searchF.getText())));
        all.addActionListener(e -> refresh(parent.store.all()));

        p.add(searchF);
        p.add(search);
        p.add(all);

        return p;
    }

    void refresh(java.util.List<Item> list) {
        model.setRowCount(0);
        for (Item it : list) {
            model.addRow(new Object[]{it.getId(), it.getName(), it.getPrice(), it.getQty()});
        }
    }

    void addItem() {
        try {
            parent.store.addItem(
                    nameF.getText().trim(),
                    Double.parseDouble(priceF.getText().trim()),
                    Integer.parseInt(qtyF.getText().trim())
            );
            refresh(parent.store.all());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"Invalid input");
        }
    }

    void updateItem() {
        int r = table.getSelectedRow();
        if (r < 0) return;

        int id = (int)model.getValueAt(r,0);

        try {
            parent.store.updateItem(
                    id,
                    nameF.getText().trim(),
                    Double.parseDouble(priceF.getText().trim()),
                    Integer.parseInt(qtyF.getText().trim())
            );
            refresh(parent.store.all());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"Invalid input");
        }
    }

    void deleteItem() {
        int r = table.getSelectedRow();
        if (r < 0) return;

        int id = (int)model.getValueAt(r,0);
        parent.store.deleteItem(id);
        refresh(parent.store.all());
    }
}