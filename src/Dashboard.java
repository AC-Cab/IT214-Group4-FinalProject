import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    public Dashboard() {
        setTitle("Hotel Reservation Management System");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel title = new JLabel(
            "HOTEL RESERVATION MANAGEMENT SYSTEM",
            SwingConstants.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel welcome = new JLabel(
            "Welcome, Admin!",
            SwingConstants.CENTER
        );
        welcome.setFont(new Font("Arial", Font.PLAIN, 18));

        JPanel menuPanel = new JPanel(new GridLayout(2, 2, 15, 15));

        JButton roomsButton = new JButton("Manage Rooms");
        JButton guestsButton = new JButton("Manage Guests");
        JButton reservationsButton = new JButton("Reservations");
        JButton billingButton = new JButton("Billing Records");

        menuPanel.add(roomsButton);
        menuPanel.add(guestsButton);
        menuPanel.add(reservationsButton);
        menuPanel.add(billingButton);

        roomsButton.addActionListener(e ->
            JOptionPane.showMessageDialog(this, "Rooms module coming soon!")
        );

        guestsButton.addActionListener(e ->
            JOptionPane.showMessageDialog(this, "Guests module coming soon!")
        );

        reservationsButton.addActionListener(e ->
            JOptionPane.showMessageDialog(this, "Reservations module coming soon!")
        );

        billingButton.addActionListener(e ->
            JOptionPane.showMessageDialog(this, "Billing module coming soon!")
        );

        panel.add(title, BorderLayout.NORTH);
        panel.add(welcome, BorderLayout.CENTER);
        panel.add(menuPanel, BorderLayout.SOUTH);

        add(panel);
    }
}