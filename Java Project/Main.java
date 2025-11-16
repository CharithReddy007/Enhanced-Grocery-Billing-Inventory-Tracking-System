import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {
    CardLayout cards = new CardLayout();
    JPanel container = new JPanel(cards);
    DataStore store = new DataStore();

    public Main() {
        setTitle("Smart Grocery Billing System");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        container.add(new LoginPanel(this), "login");
        add(container);

        setVisible(true);
    }

    public void go(String page) {
        cards.show(container, page);
    }
}