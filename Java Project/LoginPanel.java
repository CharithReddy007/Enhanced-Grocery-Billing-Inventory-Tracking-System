import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    Main parent;
    JTextField userF;
    JPasswordField passF;
    JComboBox<String> roleBox;

    public LoginPanel(Main p) {
        parent = p;
        setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10,10,10,10);

        JLabel title = new JLabel("Smart Grocery Billing System");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.gridx=0; g.gridy=0; g.gridwidth=2;
        add(title, g);

        g.gridwidth=1; g.gridy++;
        add(new JLabel("Username:"), g);
        userF = new JTextField(15);
        g.gridx=1; add(userF, g);

        g.gridx=0; g.gridy++;
        add(new JLabel("Password:"), g);
        passF = new JPasswordField(15);
        g.gridx=1; add(passF, g);

        g.gridx=0; g.gridy++;
        add(new JLabel("Role:"), g);
        roleBox = new JComboBox<>(new String[]{"USER","ADMIN"});
        g.gridx=1; add(roleBox, g);

        g.gridx=0; g.gridy++; g.gridwidth=2;
        JButton login = new JButton("Login");
        add(login, g);

        login.addActionListener(e -> authenticate());
    }

    void authenticate() {
        String user = userF.getText().trim();
        String pass = new String(passF.getPassword()).trim();
        String role = (String)roleBox.getSelectedItem();

        if (role.equals("ADMIN")) {
            if (!user.equals("admin") || !pass.equals("admin123")) {
                JOptionPane.showMessageDialog(this,"Wrong admin credentials");
                return;
            }
            parent.container.add(new AdminPanel(parent), "admin");
            parent.go("admin");
        } else {
            parent.container.add(new BillingPanel(parent, user), "bill-"+user);
            parent.go("bill-"+user);
        }
    }
}