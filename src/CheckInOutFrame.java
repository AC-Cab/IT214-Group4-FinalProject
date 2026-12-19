import database.DBConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CheckInOutFrame extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private int selectedReservationId = -1;
    private int selectedRoomId = -1;
    private String selectedStatus = "";

    public CheckInOutFrame() {
        setTitle("Check-in / Check-out - Hotel Reservation System");
        setSize(900, 480);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("CHECK-IN / CHECK-OUT MANAGEMENT");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Refresh");
        topPanel.add(btnRefresh, BorderLayout.EAST);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Res. ID", "Room ID", "Guest Name", "Room #", "Check-in Date", "Check-out Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(65);
        table.getColumnModel().getColumn(1).setMaxWidth(65);
        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton btnCheckIn = new JButton("Check-In Guest");
        JButton btnCheckOut = new JButton("Check-Out Guest");
        btnCheckIn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnCheckOut.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnPanel.add(btnCheckIn);
        btnPanel.add(btnCheckOut);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        add(mainPanel);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedReservationId = Integer.parseInt(model.getValueAt(row, 0).toString());
                selectedRoomId = Integer.parseInt(model.getValueAt(row, 1).toString());
                selectedStatus = model.getValueAt(row, 6).toString();
            }
        });

        btnRefresh.addActionListener(e -> loadReservations());
        btnCheckIn.addActionListener(e -> updateStayStatus("Checked-In", "Occupied"));
        btnCheckOut.addActionListener(e -> updateStayStatus("Checked-Out", "Available"));

        loadReservations();
    }

    private void loadReservations() {
        model.setRowCount(0);
        selectedReservationId = -1;
        selectedRoomId = -1;
        selectedStatus = "";

        String sql = "SELECT r.reservation_id, r.room_id, g.full_name, rm.room_number, "
                + "r.check_in_date, r.check_out_date, r.status "
                + "FROM reservations r "
                + "JOIN guests g ON r.guest_id = g.guest_id "
                + "JOIN rooms rm ON r.room_id = rm.room_id "
                + "WHERE r.status IN ('Pending', 'Confirmed', 'Checked-In') "
                + "ORDER BY r.check_in_date";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("reservation_id"),
                    rs.getInt("room_id"),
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

    private void updateStayStatus(String newResStatus, String newRoomStatus) {
        if (selectedReservationId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation from the table.",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (newResStatus.equals("Checked-In") && selectedStatus.equals("Checked-In")) {
            JOptionPane.showMessageDialog(this, "Guest is already checked in.");
            return;
        }
        if (newResStatus.equals("Checked-Out") && !selectedStatus.equals("Checked-In")) {
            JOptionPane.showMessageDialog(this, "Only checked-in guests can be checked out.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Mark reservation #" + selectedReservationId + " as " + newResStatus + "?",
                "Confirm " + newResStatus, JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String updateRes = "UPDATE reservations SET status = ? WHERE reservation_id = ?";
        String updateRoom = "UPDATE rooms SET status = ? WHERE room_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmtRes = conn.prepareStatement(updateRes);
                 PreparedStatement stmtRoom = conn.prepareStatement(updateRoom)) {

                stmtRes.setString(1, newResStatus);
                stmtRes.setInt(2, selectedReservationId);
                stmtRes.executeUpdate();

                stmtRoom.setString(1, newRoomStatus);
                stmtRoom.setInt(2, selectedRoomId);
                stmtRoom.executeUpdate();

                conn.commit();
                JOptionPane.showMessageDialog(this, "Successfully updated to " + newResStatus + "!");
                loadReservations();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}