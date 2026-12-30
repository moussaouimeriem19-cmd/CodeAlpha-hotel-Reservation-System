package dao;

import db.DatabaseConnection;
import model.Room;
import service.PaymentService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HotelDAO {
    private final PaymentService paymentService = new PaymentService();

    // Search rooms by category and availability
    public List<Room> searchRooms(String category, boolean onlyAvailable) throws SQLException {
        List<Room> rooms = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id, room_number, category, price_per_night, is_available FROM rooms WHERE 1=1"
        );

        boolean filterCategory = category != null && !category.equalsIgnoreCase("All");
        if (filterCategory) {
            sql.append(" AND category = ?");
        }
        if (onlyAvailable) {
            sql.append(" AND is_available = TRUE");
        }
        sql.append(" ORDER BY room_number");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            int index = 1;
            if (filterCategory) {
                stmt.setString(index++, category);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rooms.add(new Room(
                            rs.getInt("id"),
                            rs.getString("room_number"),
                            rs.getString("category"),
                            rs.getDouble("price_per_night"),
                            rs.getBoolean("is_available")
                    ));
                }
            }
        }
        return rooms;
    }

    // Book a room and record the reservation
    public int bookRoom(int roomId, String guestName, int nights, String paymentMethod) throws SQLException {
        String getRoomSql = "SELECT price_per_night, is_available FROM rooms WHERE id = ?";
        String insertResSql = "INSERT INTO reservations (room_id, guest_name, nights, total_amount, payment_status, status) " +
                              "VALUES (?, ?, ?, ?, ?, 'BOOKED')";
        String updateRoomSql = "UPDATE rooms SET is_available = FALSE WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                double pricePerNight;
                boolean isAvailable;

                try (PreparedStatement stmt = conn.prepareStatement(getRoomSql)) {
                    stmt.setInt(1, roomId);
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Room not found.");
                        }
                        pricePerNight = rs.getDouble("price_per_night");
                        isAvailable = rs.getBoolean("is_available");
                    }
                }

                if (!isAvailable) {
                    throw new SQLException("This room is no longer available.");
                }

                double totalAmount = pricePerNight * nights;
                String paymentStatus = paymentService.processPayment(totalAmount, paymentMethod);

                int reservationId;
                try (PreparedStatement stmt = conn.prepareStatement(insertResSql, Statement.RETURN_GENERATED_KEYS)) {
                    stmt.setInt(1, roomId);
                    stmt.setString(2, guestName);
                    stmt.setInt(3, nights);
                    stmt.setDouble(4, totalAmount);
                    stmt.setString(5, paymentStatus);
                    stmt.executeUpdate();

                    try (ResultSet keys = stmt.getGeneratedKeys()) {
                        if (keys.next()) {
                            reservationId = keys.getInt(1);
                        } else {
                            throw new SQLException("Failed to retrieve reservation ID.");
                        }
                    }
                }

                try (PreparedStatement stmt = conn.prepareStatement(updateRoomSql)) {
                    stmt.setInt(1, roomId);
                    stmt.executeUpdate();
                }

                conn.commit();
                return reservationId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Cancel a reservation and make the room available again
    public void cancelReservation(int reservationId) throws SQLException {
        String getResSql = "SELECT room_id, status FROM reservations WHERE id = ?";
        String cancelSql = "UPDATE reservations SET status = 'CANCELLED' WHERE id = ?";
        String freeRoomSql = "UPDATE rooms SET is_available = TRUE WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int roomId;
                String status;

                try (PreparedStatement stmt = conn.prepareStatement(getResSql)) {
                    stmt.setInt(1, reservationId);
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Reservation not found.");
                        }
                        roomId = rs.getInt("room_id");
                        status = rs.getString("status");
                    }
                }

                if ("CANCELLED".equalsIgnoreCase(status)) {
                    throw new SQLException("This reservation is already cancelled.");
                }

                try (PreparedStatement stmt = conn.prepareStatement(cancelSql)) {
                    stmt.setInt(1, reservationId);
                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt = conn.prepareStatement(freeRoomSql)) {
                    stmt.setInt(1, roomId);
                    stmt.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Load all reservations for the table
    public List<Object[]> getAllReservations() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT r.id, rm.room_number, rm.category, r.guest_name, r.nights, " +
                     "r.total_amount, r.payment_status, r.status " +
                     "FROM reservations r " +
                     "JOIN rooms rm ON r.room_id = rm.id " +
                     "ORDER BY r.id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("room_number"),
                        rs.getString("category"),
                        rs.getString("guest_name"),
                        rs.getInt("nights"),
                        rs.getDouble("total_amount"),
                        rs.getString("payment_status"),
                        rs.getString("status")
                });
            }
        }
        return list;
    }
}