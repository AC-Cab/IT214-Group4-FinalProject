import database.DBConnection;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ReservationsFrame extends JFrame {

    private JComboBox<String> cmbGuest, cmbRoom, cmbStatus;
    private JTextField txtCheckIn, txtCheckOut;
    private JTable table;
    private DefaultTableModel model;
    private int selectedReservationId = -1;

    public ReservationsFrame() {
        setTitle("Reservations - Hotel Reservation System");
        setSize(950, 540);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("RESERVATION MANAGEMENT");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Refresh");
        topPanel.add(btnRefresh, BorderLayout.EAST);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Center: Table
        model = new DefaultTableModel(
                new String[]{"ID", "Guest", "Room", "Check-In", "Check-Out", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom: Form + Buttons
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        JPanel formPanel = new JPanel(new GridLayout(3, 4, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Reservation Details (Dates: YYYY-MM-DD)"));

        formPanel.add(new JLabel("Guest:"));
        cmbGuest = new JComboBox<>();
        formPanel.add(cmbGuest);

        formPanel.add(new JLabel("Room:"));
        cmbRoom = new JComboBox<>();
        formPanel.add(cmbRoom);

        formPanel.add(new JLabel("Check-in Date:"));
        txtCheckIn = new JTextField(LocalDate.now().toString());
        formPanel.add(txtCheckIn);

        formPanel.add(new JLabel("Check-out Date:"));
        txtCheckOut = new JTextField(LocalDate.now().plusDays(1).toString());
        formPanel.add(txtCheckOut);

        formPanel.add(new JLabel("Status:"));
        cmbStatus = new JComboBox<>(new String[]{"Pending", "Confirmed", "Cancelled"});
        formPanel.add(cmbStatus);

        formPanel.add(new JLabel(""));
        formPanel.add(new JLabel(""));
        bottomPanel.add(formPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnAdd = new JButton("Add Reservation");
        JButton btnUpdate = new JButton("Update Status");
        JButton btnDelete = new JButton("Delete Reservation");
        JButton btnClear = new JButton("Clear");
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);
        bottomPanel.add(btnPanel, BorderLayout.SOUTH);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        add(mainPanel);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedReservationId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtCheckIn.setText(model.getValueAt(row, 3).toString());
                txtCheckOut.setText(model.getValueAt(row, 4).toString());
                cmbStatus.setSelectedItem(model.getValueAt(row, 5).toString());
            }
        });

        btnAdd.addActionListener(e -> addReservation());
        btnUpdate.addActionListener(e -> updateStatus());
        btnDelete.addActionListener(e -> deleteReservation());
        btnClear.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> {
            loadGuestsAndRooms();
            loadReservations();
        });

        loadGuestsAndRooms();
        loadReservations();
    }

    private void loadGuestsAndRooms() {
        cmbGuest.removeAllItems();
        cmbRoom.removeAllItems();

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement("SELECT guest_id, full_name FROM guests ORDER BY full_name");
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    cmbGuest.addItem(rs.getInt("guest_id") + " - " + rs.getString("full_name"));
                }
            }
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT room_id, room_number, room_type, price_per_night FROM rooms WHERE status != 'Maintenance' ORDER BY room_number");
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    cmbRoom.addItem(rs.getInt("room_id") + " - Room " + rs.getString("room_number")
                            + " (" + rs.getString("room_type") + " - " + String.format("%.2f", rs.getDouble("price_per_night")) + ")");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading dropdowns: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadReservations() {
        model.setRowCount(0);
        String sql = "SELECT r.reservation_id, g.full_name, rm.room_number, r.check_in_date, r.check_out_date, r.status "
                + "FROM reservations r "
                + "JOIN guests g ON r.guest_id = g.guest_id "
                + "JOIN rooms rm ON r.room_id = rm.room_id "
                + "ORDER BY r.reservation_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("reservation_id"),
                    rs.getString("full_name"),
                    rs.getString("room_number"),
                    rs.getDate("check_in_date"),
                    rs.getDate("check_out_date"),
                    rs.getString("status")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading reservations: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int extractId(String item) {
        return Integer.parseInt(item.split(" - ")[0].trim());
    }

    private void addReservation() {
        if (cmbGuest.getSelectedItem() == null || cmbRoom.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please add at least one guest and one available room first.");
            return;
        }

        LocalDate checkIn, checkOut;
        try {
            checkIn = LocalDate.parse(txtCheckIn.getText().trim());
            checkOut = LocalDate.parse(txtCheckOut.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD (e.g., 2026-12-20).",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        if (nights <= 0) {
            JOptionPane.showMessageDialog(this, "Check-out date must be after Check-in date.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int guestId = extractId(cmbGuest.getSelectedItem().toString());
        int roomId = extractId(cmbRoom.getSelectedItem().toString());
        String status = cmbStatus.getSelectedItem().toString();

        String conflictSql = "SELECT COUNT(*) FROM reservations "
                + "WHERE room_id = ? AND status IN ('Pending', 'Confirmed', 'Checked-In') "
                + "AND (? < check_out_date AND ? > check_in_date)";

        String priceSql = "SELECT price_per_night FROM rooms WHERE room_id = ?";
        String insertResSql = "INSERT INTO reservations (guest_id, room_id, check_in_date, check_out_date, status) VALUES (?, ?, ?, ?, ?)";
        String insertBillSql = "INSERT INTO billing (reservation_id, total_amount, payment_status) VALUES (?, ?, 'Unpaid')";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement conflictStmt = conn.prepareStatement(conflictSql)) {
                conflictStmt.setInt(1, roomId);
                conflictStmt.setDate(2, Date.valueOf(checkIn));
                conflictStmt.setDate(3, Date.valueOf(checkOut));
                try (ResultSet rs = conflictStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this,
                                "Scheduling conflict! This room is already booked for the selected dates.",
                                "Room Unavailable", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }

            double pricePerNight = 0;
            try (PreparedStatement priceStmt = conn.prepareStatement(priceSql)) {
                priceStmt.setInt(1, roomId);
                try (ResultSet rs = priceStmt.executeQuery()) {
                    if (rs.next()) pricePerNight = rs.getDouble("price_per_night");
                }
            }
            double totalAmount = nights * pricePerNight;

            conn.setAutoCommit(false);
            try (PreparedStatement resStmt = conn.prepareStatement(insertResSql, Statement.RETURN_GENERATED_KEYS)) {
                resStmt.setInt(1, guestId);
                resStmt.setInt(2, roomId);
                resStmt.setDate(3, Date.valueOf(checkIn));
                resStmt.setDate(4, Date.valueOf(checkOut));
                resStmt.setString(5, status);
                resStmt.executeUpdate();

                int newResId = -1;
                try (ResultSet keys = resStmt.getGeneratedKeys()) {
                    if (keys.next()) newResId = keys.getInt(1);
                }

                try (PreparedStatement billStmt = conn.prepareStatement(insertBillSql)) {
                    billStmt.setInt(1, newResId);
                    billStmt.setDouble(2, totalAmount);
                    billStmt.executeUpdate();
                }

                conn.commit();
                JOptionPane.showMessageDialog(this,
                        "Reservation added! (" + nights + " night(s), Total: PHP " + String.format("%.2f", totalAmount) + ")");
                clearForm();
                loadReservations();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding reservation: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStatus() {
        if (selectedReservationId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation from the table.");
            return;
        }
        String sql = "UPDATE reservations SET status = ? WHERE reservation_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cmbStatus.getSelectedItem().toString());
            stmt.setInt(2, selectedReservationId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Reservation status updated!");
            clearForm();
            loadReservations();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating reservation: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteReservation() {
        if (selectedReservationId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation from the table to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this reservation and its billing record?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM reservations WHERE reservation_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, selectedReservationId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Reservation deleted successfully!");
            clearForm();
            loadReservations();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting reservation: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        selectedReservationId = -1;
        txtCheckIn.setText(LocalDate.now().toString());
        txtCheckOut.setText(LocalDate.now().plusDays(1).toString());
        cmbStatus.setSelectedIndex(0);
        table.clearSelection();
    }
}