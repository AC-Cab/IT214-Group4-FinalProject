import database.DBConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class RoomsFrame extends JFrame {

    private JTextField txtRoomNumber, txtPrice, txtSearch;
    private JComboBox<String> cmbRoomType, cmbStatus;
    private JTable table;
    private DefaultTableModel model;
    private int selectedRoomId = -1;

    public RoomsFrame() {
        setTitle("Manage Rooms - Hotel Reservation System");
        setSize(850, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top: Search Bar
        JPanel topPanel = new JPanel(new BorderLayout(10, 5));
        JLabel lblTitle = new JLabel("ROOM MANAGEMENT");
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
        model = new DefaultTableModel(new String[]{"ID", "Room Number", "Room Type", "Price / Night", "Status"}, 0) {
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
        formPanel.setBorder(BorderFactory.createTitledBorder("Room Details"));

        formPanel.add(new JLabel("Room Number:"));
        txtRoomNumber = new JTextField();
        formPanel.add(txtRoomNumber);

        formPanel.add(new JLabel("Room Type:"));
        cmbRoomType = new JComboBox<>(new String[]{"Standard", "Deluxe", "Suite", "Family"});
        formPanel.add(cmbRoomType);

        formPanel.add(new JLabel("Price per Night:"));
        txtPrice = new JTextField();
        formPanel.add(txtPrice);

        formPanel.add(new JLabel("Status:"));
        cmbStatus = new JComboBox<>(new String[]{"Available", "Occupied", "Maintenance"});
        formPanel.add(cmbStatus);
        bottomPanel.add(formPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnAdd = new JButton("Add Room");
        JButton btnUpdate = new JButton("Update Room");
        JButton btnDelete = new JButton("Delete Room");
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
                selectedRoomId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtRoomNumber.setText(model.getValueAt(row, 1).toString());
                cmbRoomType.setSelectedItem(model.getValueAt(row, 2).toString());
                txtPrice.setText(model.getValueAt(row, 3).toString());
                cmbStatus.setSelectedItem(model.getValueAt(row, 4).toString());
            }
        });

        btnAdd.addActionListener(e -> addRoom());
        btnUpdate.addActionListener(e -> updateRoom());
        btnDelete.addActionListener(e -> deleteRoom());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> loadRooms(txtSearch.getText().trim()));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadRooms("");
        });

        loadRooms("");
    }

    private void loadRooms(String keyword) {
        model.setRowCount(0);
        String sql = keyword.isEmpty()
                ? "SELECT room_id, room_number, room_type, price_per_night, status FROM rooms ORDER BY room_number"
                : "SELECT room_id, room_number, room_type, price_per_night, status FROM rooms "
                + "WHERE room_number LIKE ? OR room_type LIKE ? OR status LIKE ? ORDER BY room_number";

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
                        rs.getInt("room_id"),
                        rs.getString("room_number"),
                        rs.getString("room_type"),
                        String.format("%.2f", rs.getDouble("price_per_night")),
                        rs.getString("status")
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading rooms: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Double validateAndGetPrice() {
        String roomNum = txtRoomNumber.getText().trim();
        String priceText = txtPrice.getText().trim();
        if (roomNum.isEmpty() || priceText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Room Number and Price are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        try {
            double price = Double.parseDouble(priceText);
            if (price <= 0) {
                JOptionPane.showMessageDialog(this, "Price must be greater than 0.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            return price;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for Price.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private void addRoom() {
        Double price = validateAndGetPrice();
        if (price == null) return;

        String sql = "INSERT INTO rooms (room_number, room_type, price_per_night, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, txtRoomNumber.getText().trim());
            stmt.setString(2, cmbRoomType.getSelectedItem().toString());
            stmt.setDouble(3, price);
            stmt.setString(4, cmbStatus.getSelectedItem().toString());
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Room added successfully!");
            clearForm();
            loadRooms("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding room: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateRoom() {
        if (selectedRoomId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a room from the table to update.",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Double price = validateAndGetPrice();
        if (price == null) return;

        String sql = "UPDATE rooms SET room_number = ?, room_type = ?, price_per_night = ?, status = ? WHERE room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, txtRoomNumber.getText().trim());
            stmt.setString(2, cmbRoomType.getSelectedItem().toString());
            stmt.setDouble(3, price);
            stmt.setString(4, cmbStatus.getSelectedItem().toString());
            stmt.setInt(5, selectedRoomId);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Room updated successfully!");
            clearForm();
            loadRooms("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating room: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteRoom() {
        if (selectedRoomId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a room from the table to delete.",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this room?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM rooms WHERE room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, selectedRoomId);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Room deleted successfully!");
            clearForm();
            loadRooms("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Cannot delete room (it may be linked to a reservation).\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        selectedRoomId = -1;
        txtRoomNumber.setText("");
        cmbRoomType.setSelectedIndex(0);
        txtPrice.setText("");
        cmbStatus.setSelectedIndex(0);
        table.clearSelection();
    }
}