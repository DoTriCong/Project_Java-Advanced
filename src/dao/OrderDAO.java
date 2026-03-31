package dao;

import model.Order;
import utils.DBConnection;
import exception.DatabaseException;
import exception.ResourceNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// OrderDAO - Data Access Object cho Order
public class OrderDAO {

   // Thêm order mới
    public int addOrder(Order order) throws DatabaseException {
        String sql = "INSERT INTO orders (booking_id, user_id, total_price, status, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, order.getBookingId());
            stmt.setInt(2, order.getUserId());
            stmt.setDouble(3, order.getTotalPrice());
            stmt.setString(4, order.getStatus());
            stmt.setLong(5, order.getCreatedAt());
            stmt.setLong(6, order.getUpdatedAt());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return -1;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi thêm order: " + e.getMessage(), e);
        }
    }

    // Lấy order theo ID
    public Order getOrderById(int orderId) throws DatabaseException, ResourceNotFoundException {
        String sql = "SELECT * FROM orders WHERE order_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapOrder(rs);
            }
            throw new ResourceNotFoundException("Không tìm thấy order với ID: " + orderId);
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy order: " + e.getMessage(), e);
        }
    }

   // Lấy tất cả order
    public List<Order> getAllOrders() throws DatabaseException {
        String sql = "SELECT * FROM orders";
        List<Order> orders = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
            return orders;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy danh sách order: " + e.getMessage(), e);
        }
    }

   // Lấy order theo user ID
    public List<Order> getOrdersByUserId(int userId) throws DatabaseException {
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC";
        List<Order> orders = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
            return orders;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy order của user: " + e.getMessage(), e);
        }
    }

    // Lấy order theo booking ID
    public Order getOrderByBookingId(int bookingId) throws DatabaseException, ResourceNotFoundException {
        String sql = "SELECT * FROM orders WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookingId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapOrder(rs);
            }
            throw new ResourceNotFoundException("Không tìm thấy order cho booking ID: " + bookingId);
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy order theo booking: " + e.getMessage(), e);
        }
    }

    // Lấy order đang xử lý (chưa hoàn thành hoặc hủy)
    public List<Order> getPendingOrders() throws DatabaseException {
        // Chỉ lấy những order có items (có ít nhất 1 order_item)
        String sql = "SELECT DISTINCT o.* FROM orders o " +
                     "INNER JOIN order_items oi ON o.order_id = oi.order_id " +
                     "WHERE o.status != 'COMPLETED' AND o.status != 'CANCELLED' " +
                     "ORDER BY o.created_at DESC";
        List<Order> orders = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
            return orders;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy order đang xử lý: " + e.getMessage(), e);
        }
    }

   // Cập nhật order
    public void updateOrder(Order order) throws DatabaseException {
        String sql = "UPDATE orders SET total_price = ?, status = ?, updated_at = ? WHERE order_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, order.getTotalPrice());
            stmt.setString(2, order.getStatus());
            stmt.setLong(3, System.currentTimeMillis());
            stmt.setInt(4, order.getOrderId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi cập nhật order: " + e.getMessage(), e);
        }
    }

    // Cập nhật trạng thái order
    public void updateOrderStatus(int orderId, String status) throws DatabaseException {
        String sql = "UPDATE orders SET status = ?, updated_at = ? WHERE order_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setLong(2, System.currentTimeMillis());
            stmt.setInt(3, orderId);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi cập nhật trạng thái order: " + e.getMessage(), e);
        }
    }

    // Xóa order
    public void deleteOrder(int orderId) throws DatabaseException {
        String sql = "DELETE FROM orders WHERE order_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi xóa order: " + e.getMessage(), e);
        }
    }

   // Chuyển đổi ResultSet thành Order
    private Order mapOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setBookingId(rs.getInt("booking_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setTotalPrice(rs.getDouble("total_price"));
        order.setStatus(rs.getString("status"));
        order.setCreatedAt(rs.getLong("created_at"));
        order.setUpdatedAt(rs.getLong("updated_at"));
        return order;
    }
}
