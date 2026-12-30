package ui;

import dao.HotelDAO;
import model.Room;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class HotelReservationGUI extends JFrame {
    private final HotelDAO dao = new HotelDAO();

    private final JComboBox<String> categoryCombo = new JComboBox<>(new String[]{"All", "Standard", "Deluxe", "Suite"});
    private final JCheckBox onlyAvailableCheck = new JCheckBox("Available only", true);
    private final JComboBox<Room> roomCombo = new JComboBox<>();

    private final JTextField guestNameField = new JTextField(16);
    private final JSpinner nightsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
    private final JComboBox<String> paymentCombo = new JComboBox<>(new String[]{"Card", "Cash", "Bank Transfer"});

    private final DefaultTableModel reservationsModel = new DefaultTableModel(
            new String[]{"ID", "Room", "Category", "Guest", "Nights", "Total", "Payment", "Status"}, 0
    );
    private final JTable reservationsTable = new JTable(reservationsModel);

    public HotelReservationGUI() {
        setTitle("Hotel Reservation System - CodeAlpha");
        setSize(1020, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(buildSearchPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        reservationsTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {50, 70, 90, 150, 65, 95, 160, 110};
        for (int i = 0; i < widths.length && i < reservationsTable.getColumnCount(); i++) {
            reservationsTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        loadRooms();
        loadReservations();
    }

    private JPanel buildSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Room Search"));

        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> loadRooms());

        panel.add(new JLabel("Category:"));
        panel.add(categoryCombo);
        panel.add(onlyAvailableCheck);
        panel.add(searchBtn);
        return panel;
    }

    private JSplitPane buildCenterPanel() {
        JPanel bookingPanel = new JPanel(new GridBagLayout());
        bookingPanel.setBorder(BorderFactory.createTitledBorder("New Reservation"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JButton bookBtn = new JButton("Book");
        bookBtn.addActionListener(e -> bookRoom());

        gbc.gridx = 0; gbc.gridy = 0; bookingPanel.add(new JLabel("Room:"), gbc);
        gbc.gridx = 1; bookingPanel.add(roomCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; bookingPanel.add(new JLabel("Guest Name:"), gbc);
        gbc.gridx = 1; bookingPanel.add(guestNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; bookingPanel.add(new JLabel("Nights:"), gbc);
        gbc.gridx = 1; bookingPanel.add(nightsSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 3; bookingPanel.add(new JLabel("Payment:"), gbc);
        gbc.gridx = 1; bookingPanel.add(paymentCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        bookingPanel.add(bookBtn, gbc);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Reservations"));
        tablePanel.add(new JScrollPane(reservationsTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, bookingPanel, tablePanel);
        split.setDividerLocation(330);
        return split;
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        JButton refreshBtn = new JButton("Refresh");
        JButton cancelBtn = new JButton("Cancel Selected Reservation");

        refreshBtn.addActionListener(e -> {
            loadRooms();
            loadReservations();
        });
        cancelBtn.addActionListener(e -> cancelSelectedReservation());

        panel.add(refreshBtn);
        panel.add(cancelBtn);
        return panel;
    }

    private void loadRooms() {
        try {
            String category = (String) categoryCombo.getSelectedItem();
            boolean onlyAvailable = onlyAvailableCheck.isSelected();
            List<Room> rooms = dao.searchRooms(category, onlyAvailable);

            roomCombo.removeAllItems();
            for (Room r : rooms) {
                roomCombo.addItem(r);
            }
        } catch (SQLException e) {
            showError("Error loading rooms: " + e.getMessage());
        }
    }

    private void bookRoom() {
        Room selectedRoom = (Room) roomCombo.getSelectedItem();
        String guestName = guestNameField.getText().trim();

        if (selectedRoom == null) {
            showError("No available room selected.");
            return;
        }
        if (guestName.isEmpty()) {
            showError("Please enter the guest name.");
            return;
        }

        int nights = (Integer) nightsSpinner.getValue();
        String paymentMethod = (String) paymentCombo.getSelectedItem();

        try {
            int resId = dao.bookRoom(selectedRoom.getId(), guestName, nights, paymentMethod);
            JOptionPane.showMessageDialog(this, "Reservation confirmed! ID: " + resId);
            guestNameField.setText("");
            loadRooms();
            loadReservations();
        } catch (SQLException e) {
            showError("Booking error: " + e.getMessage());
        }
    }

    private void cancelSelectedReservation() {
        int row = reservationsTable.getSelectedRow();
        if (row == -1) {
            showError("Select a reservation in the table.");
            return;
        }

        int reservationId = (int) reservationsModel.getValueAt(row, 0);
        try {
            dao.cancelReservation(reservationId);
            JOptionPane.showMessageDialog(this, "Reservation cancelled.");
            loadRooms();
            loadReservations();
        } catch (SQLException e) {
            showError("Cancellation error: " + e.getMessage());
        }
    }

    private void loadReservations() {
        try {
            reservationsModel.setRowCount(0);
            for (Object[] row : dao.getAllReservations()) {
                reservationsModel.addRow(row);
            }
        } catch (SQLException e) {
            showError("Error loading reservations: " + e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HotelReservationGUI().setVisible(true));
    }
}