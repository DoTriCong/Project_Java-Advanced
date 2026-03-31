package dao;

import model.Booking;
import utils.DBConnection;
import exception.DatabaseException;
import exception.ResourceNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    // Thêm booking mới
    public int addBooking(Booking booking) throws DatabaseException {
        String sql = "INSERT INTO bookings (user_id, pc_id, start_time, end_time, estimated_price, actual_price, status, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, booking.getUserId());
            stmt.setInt(2, booking.getPcId());
            stmt.setLong(3, booking.getStartTime());
            stmt.setLong(4, booking.getEndTime());
            stmt.setDouble(5, booking.getEstimatedPrice());
            stmt.setDouble(6, booking.getActualPrice());
            stmt.setString(7, booking.getStatus());
            stmt.setLong(8, booking.getCreatedAt());
            stmt.setLong(9, booking.getUpdatedAt());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return -1;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi thêm booking: " + e.getMessage(), e);
        }
    }

  // Lấy booking theo ID
    public Booking getBookingById(int bookingId) throws DatabaseException, ResourceNotFoundException {
        String sql = "SELECT * FROM bookings WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookingId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapBooking(rs);
            }
            throw new ResourceNotFoundException("Không tìm thấy booking với ID: " + bookingId);
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy booking: " + e.getMessage(), e);
        }
    }

    // Lấy tất cả booking
    public List<Booking> getAllBookings() throws DatabaseException {
        String sql = "SELECT * FROM bookings";
        List<Booking> bookings = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                bookings.add(mapBooking(rs));
            }
            return bookings;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy danh sách booking: " + e.getMessage(), e);
        }
    }

    // Lấy booking của một user
    public List<Booking> getBookingsByUserId(int userId) throws DatabaseException {
        String sql = "SELECT * FROM bookings WHERE user_id = ? ORDER BY created_at DESC";
        List<Booking> bookings = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                bookings.add(mapBooking(rs));
            }
            return bookings;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy booking của user: " + e.getMessage(), e);
        }
    }

    // Lấy booking của một PC
    public List<Booking> getBookingsByPCId(int pcId) throws DatabaseException {
        String sql = "SELECT * FROM bookings WHERE pc_id = ? AND status != 'CANCELLED' ORDER BY start_time ASC";
        List<Booking> bookings = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, pcId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                bookings.add(mapBooking(rs));
            }
            return bookings;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy booking của PC: " + e.getMessage(), e);
        }
    }

   // Kiểm tra xung đột booking
    public boolean hasConflict(int pcId, long startTime, long endTime) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM bookings WHERE pc_id = ? AND status != 'CANCELLED' " +
                     "AND ((start_time < ? AND end_time > ?) OR (start_time < ? AND end_time > ?))";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, pcId);
            stmt.setLong(2, endTime);
            stmt.setLong(3, startTime);
            stmt.setLong(4, endTime);
            stmt.setLong(5, startTime);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi kiểm tra xung đột: " + e.getMessage(), e);
        }
    }

   // Cập nhật booking
    public void updateBooking(Booking booking) throws DatabaseException {
        String sql = "UPDATE bookings SET status = ?, estimated_price = ?, actual_price = ?, updated_at = ? WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, booking.getStatus());
            stmt.setDouble(2, booking.getEstimatedPrice());
            stmt.setDouble(3, booking.getActualPrice());
            stmt.setLong(4, System.currentTimeMillis());
            stmt.setInt(5, booking.getBookingId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi cập nhật booking: " + e.getMessage(), e);
        }
    }

   // Cập nhật trạng thái booking
    public void updateBookingStatus(int bookingId, String status) throws DatabaseException {
        String sql = "UPDATE bookings SET status = ?, updated_at = ? WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setLong(2, System.currentTimeMillis());
            stmt.setInt(3, bookingId);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi cập nhật trạng thái booking: " + e.getMessage(), e);
        }
    }

    // Xóa booking
    public void deleteBooking(int bookingId) throws DatabaseException {
        String sql = "DELETE FROM bookings WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookingId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi xóa booking: " + e.getMessage(), e);
        }
    }

   // Chuyển ResultSet thành Booking
    private Booking mapBooking(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingId(rs.getInt("booking_id"));
        booking.setUserId(rs.getInt("user_id"));
        booking.setPcId(rs.getInt("pc_id"));
        booking.setStartTime(rs.getLong("start_time"));
        booking.setEndTime(rs.getLong("end_time"));
        booking.setEstimatedPrice(rs.getDouble("estimated_price"));
        booking.setActualPrice(rs.getDouble("actual_price"));
        booking.setStatus(rs.getString("status"));
        booking.setCreatedAt(rs.getLong("created_at"));
        booking.setUpdatedAt(rs.getLong("updated_at"));
        return booking;
    }
}
