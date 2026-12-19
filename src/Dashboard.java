import java.awt.*;
import javax.swing.*;

public class Dashboard extends JFrame {

    private String currentUser;
    private String currentRole;

    public Dashboard() {
        this("Hotel Administrator", "Admin");
    }

    public Dashboard(String fullName, String role) {
        this.currentUser = fullName;
        this.currentRole = role;

        setTitle("Dashboard - Hotel Reservation System");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("HOTEL RESERVATION MANAGEMENT SYSTEM", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        JLabel lblWelcome = new JLabel("Welcome, " + currentUser + " (" + currentRole + ")", SwingConstants.CENTER);
        lblWelcome.setFont(new Font("SansSerif", Font.PLAIN, 14));
        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblWelcome, BorderLayout.SOUTH);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Module Buttons
        JPanel gridPanel = new JPanel(new GridLayout(3, 2, 15, 15));
        JButton btnRooms = createModuleButton("Manage Rooms");
        JButton btnGuests = createModuleButton("Manage Guests");
        JButton btnReservations = createModuleButton("Reservations");
        JButton btnCheckInOut = createModuleButton("Check-in / Check-out");
        JButton btnBilling = createModuleButton("Billing Records");
        JButton btnLogout = createModuleButton("Logout");

        btnRooms.addActionListener(e -> new RoomsFrame().setVisible(true));
        btnGuests.addActionListener(e -> new GuestsFrame().setVisible(true));
        btnReservations.addActionListener(e -> showPlaceholder("Reservations"));
        btnCheckInOut.addActionListener(e -> new CheckInOutFrame().setVisible(true));       
        btnBilling.addActionListener(e -> showPlaceholder("Billing Records"));
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to logout?",
                    "Confirm Logout",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                new Login().setVisible(true);
                dispose();
            }
        });

        gridPanel.add(btnRooms);
        gridPanel.add(btnGuests);
        gridPanel.add(btnReservations);
        gridPanel.add(btnCheckInOut);
        gridPanel.add(btnBilling);
        gridPanel.add(btnLogout);

        mainPanel.add(gridPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JButton createModuleButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setFocusPainted(false);
        return btn;
    }

    private void showPlaceholder(String module) {
        JOptionPane.showMessageDialog(this, module + " module coming next!");
    }
}