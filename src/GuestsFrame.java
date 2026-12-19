import database.DBConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class GuestsFrame extends JFrame {

    private JTextField txtFullName, txtContact, txtEmail, txtAddress, txtSearch;
    private JTable table;
    private DefaultTableModel model;
    private int selectedGuestId = -1;

    public GuestsFrame() {
        setTitle("Manage Guests - Hotel Reservation System");
        setSize(900, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top: Search Bar
        JPanel topPanel = new JPanel(new BorderLayout(10, 5));
        JLabel lblTitle = new JLabel("GUEST MANAGEMENT");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.add(new JLabel("Search:"));
        txtSearch = new JTextField(15);
        JButton btnSearch = new JButton("Search");
        JButton btnRefresh = new JButton("Refresh");
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);
        topPanel.add(searchPanel, BorderLayout.EAST);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Center: Table
        model = new DefaultTableModel(new String[]{"ID", "Full Name", "Contact Number", "Email", "Address"}, 0) {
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
        JPanel formPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Guest Details"));

        formPanel.add(new JLabel("Full Name:"));
        txtFullName = new JTextField();
        formPanel.add(txtFullName);

        formPanel.add(new JLabel("Contact Number:"));
        txtContact = new JTextField();
        formPanel.add(txtContact);

        formPanel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        formPanel.add(txtEmail);

        formPanel.add(new JLabel("Address:"));
        txtAddress = new JTextField();
        formPanel.add(txtAddress);
        bottomPanel.add(formPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnAdd = new JButton("Add Guest");
        JButton btnUpdate = new JButton("Update Guest");
        JButton btnDelete = new JButton("Delete Guest");
        JButton btnClear = new JButton("Clear");
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);
        bottomPanel.add(btnPanel, BorderLayout.SOUTH);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        add(mainPanel);

        // Event Listeners
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedGuestId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtFullName.setText(model.getValueAt(row, 1).toString());
                txtContact.setText(model.getValueAt(row, 2).toString());
                txtEmail.setText(model.getValueAt(row, 3) != null ? model.getValueAt(row, 3).toString() : "");
                txtAddress.setText(model.getValueAt(row, 4) != null ? model.getValueAt(row, 4).toString() : "");
            }
        });

        btnAdd.addActionListener(e -> addGuest());
        btnUpdate.addActionListener(e -> updateGuest());
        btnDelete.addActionListener(e -> deleteGuest());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> loadGuests(txtSearch.getText().trim()));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadGuests("");
        });

        loadGuests("");
    }

    private void loadGuests(String keyword) {
        model.setRowCount(0);
        String sql = keyword.isEmpty()
                ? "SELECT guest_id, full_name, contact_number, email, address FROM guests ORDER BY full_name"
                : "SELECT guest_id, full_name, contact_number, email, address FROM guests "
                + "WHERE full_name LIKE ? OR contact_number LIKE ? OR email LIKE ? ORDER BY full_name";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (!keyword.isEmpty()) {
                String pattern = "%" + keyword + "%";
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
                stmt.setString(3, pattern);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("guest_id"),
                        rs.getString("full_name"),
                        rs.getString("contact_number"),
                        rs.getString("email"),
                        rs.getString("address")
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading guests: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateForm() {
        if (txtFullName.getText().trim().isEmpty() || txtContact.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name and Contact Number are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void addGuest() {
        if (!validateForm()) return;

        String sql = "INSERT INTO guests (full_name, contact_number, email, address) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, txtFullName.getText().trim());
            stmt.setString(2, txtContact.getText().trim());
            String email = txtEmail.getText().trim();
            stmt.setString(3, email.isEmpty() ? null : email);
            stmt.setString(4, txtAddress.getText().trim());
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Guest added successfully!");
            clearForm();
            loadGuests("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding guest: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateGuest() {
        if (selectedGuestId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a guest from the table to update.",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateForm()) return;

        String sql = "UPDATE guests SET full_name = ?, contact_number = ?, email = ?, address = ? WHERE guest_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, txtFullName.getText().trim());
            stmt.setString(2, txtContact.getText().trim());
            String email = txtEmail.getText().trim();
            stmt.setString(3, email.isEmpty() ? null : email);
            stmt.setString(4, txtAddress.getText().trim());
            stmt.setInt(5, selectedGuestId);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Guest updated successfully!");
            clearForm();
            loadGuests("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating guest: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteGuest() {
        if (selectedGuestId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a guest from the table to delete.",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this guest?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM guests WHERE guest_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, selectedGuestId);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Guest deleted successfully!");
            clearForm();
            loadGuests("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Cannot delete guest (they may have an existing reservation).\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        selectedGuestId = -1;
        txtFullName.setText("");
        txtContact.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        table.clearSelection();
    }
}