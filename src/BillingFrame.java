import database.DBConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class BillingFrame extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> cmbMethod;
    private int selectedBillId = -1;

    public BillingFrame() {
        setTitle("Billing Records - Hotel Reservation System");
        setSize(920, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("BILLING RECORDS");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Refresh");
        topPanel.add(btnRefresh, BorderLayout.EAST);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Bill ID", "Res. ID", "Guest Name", "Room #", "Total Amount", "Status", "Method", "Payment Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(1).setMaxWidth(60);
        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        bottomPanel.add(new JLabel("Payment Method:"));
        cmbMethod = new JComboBox<>(new String[]{"Cash", "GCash", "Credit Card", "Bank Transfer"});
        bottomPanel.add(cmbMethod);

        JButton btnMarkPaid = new JButton("Mark as Paid");
        JButton btnMarkUnpaid = new JButton("Mark as Unpaid");
        btnMarkPaid.setFont(new Font("SansSerif", Font.BOLD, 13));
        bottomPanel.add(btnMarkPaid);
        bottomPanel.add(btnMarkUnpaid);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedBillId = Integer.parseInt(model.getValueAt(row, 0).toString());
            }
        });

        btnRefresh.addActionListener(e -> loadBills());
        btnMarkPaid.addActionListener(e -> updatePaymentStatus("Paid"));
        btnMarkUnpaid.addActionListener(e -> updatePaymentStatus("Unpaid"));

        loadBills();
    }

    private void loadBills() {
        model.setRowCount(0);
        selectedBillId = -1;

        String sql = "SELECT b.bill_id, b.reservation_id, g.full_name, rm.room_number, "
                + "b.total_amount, b.payment_status, b.payment_method, b.payment_date "
                + "FROM billing b "
                + "JOIN reservations r ON b.reservation_id = r.reservation_id "
                + "JOIN guests g ON r.guest_id = g.guest_id "
                + "JOIN rooms rm ON r.room_id = rm.room_id "
                + "ORDER BY b.bill_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("bill_id"),
                    rs.getInt("reservation_id"),
                    rs.getString("full_name"),
                    rs.getString("room_number"),
                    String.format("PHP %.2f", rs.getDouble("total_amount")),
                    rs.getString("payment_status"),
                    rs.getString("payment_method") != null ? rs.getString("payment_method") : "-",
                    rs.getTimestamp("payment_date") != null ? rs.getTimestamp("payment_date").toString() : "-"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading billing records: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePaymentStatus(String newStatus) {
        if (selectedBillId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a billing record first.");
            return;
        }

        String sql = newStatus.equals("Paid")
                ? "UPDATE billing SET payment_status = 'Paid', payment_method = ?, payment_date = NOW() WHERE bill_id = ?"
                : "UPDATE billing SET payment_status = 'Unpaid', payment_method = NULL, payment_date = NULL WHERE bill_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (newStatus.equals("Paid")) {
                stmt.setString(1, cmbMethod.getSelectedItem().toString());
                stmt.setInt(2, selectedBillId);
            } else {
                stmt.setInt(1, selectedBillId);
            }

            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Payment status updated to " + newStatus + "!");
            loadBills();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating billing record: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}