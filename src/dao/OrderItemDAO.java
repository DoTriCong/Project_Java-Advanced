package dao;

import model.OrderItem;
import utils.DBConnection;
import exception.DatabaseException;
import exception.ResourceNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// OrderItemDAO - Data Access Object cho OrderItem
public class OrderItemDAO {

    // Thêm order item mới
    public int addOrderItem(OrderItem orderItem) throws DatabaseException {
        String sql = "INSERT INTO order_items (order_id, food_id, quantity, price, subtotal, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, orderItem.getOrderId());
            stmt.setInt(2, orderItem.getFoodId());
            stmt.setInt(3, orderItem.getQuantity());
            stmt.setDouble(4, orderItem.getPrice());
            stmt.setDouble(5, orderItem.getSubtotal());
            stmt.setLong(6, orderItem.getCreatedAt());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return -1;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi thêm order item: " + e.getMessage(), e);
        }
    }

    // Lấy order item theo ID
    public OrderItem getOrderItemById(int orderItemId) throws DatabaseException, ResourceNotFoundException {
        String sql = "SELECT * FROM order_items WHERE order_item_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderItemId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapOrderItem(rs);
            }
            throw new ResourceNotFoundException("Không tìm thấy order item với ID: " + orderItemId);
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy order item: " + e.getMessage(), e);
        }
    }

    // Lấy tất cả order items của một order
    public List<OrderItem> getOrderItemsByOrderId(int orderId) throws DatabaseException {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        List<OrderItem> items = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                items.add(mapOrderItem(rs));
            }
            return items;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy order items: " + e.getMessage(), e);
        }
    }

    // Lấy tất cả order items
    public List<OrderItem> getAllOrderItems() throws DatabaseException {
        String sql = "SELECT * FROM order_items";
        List<OrderItem> items = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                items.add(mapOrderItem(rs));
            }
            return items;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy danh sách order items: " + e.getMessage(), e);
        }
    }

    // Cập nhật order item
    public void updateOrderItem(OrderItem orderItem) throws DatabaseException {
        String sql = "UPDATE order_items SET quantity = ?, price = ?, subtotal = ? WHERE order_item_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderItem.getQuantity());
            stmt.setDouble(2, orderItem.getPrice());
            stmt.setDouble(3, orderItem.getSubtotal());
            stmt.setInt(4, orderItem.getOrderItemId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi cập nhật order item: " + e.getMessage(), e);
        }
    }

    // Xóa order item
    public void deleteOrderItem(int orderItemId) throws DatabaseException {
        String sql = "DELETE FROM order_items WHERE order_item_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderItemId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi xóa order item: " + e.getMessage(), e);
        }
    }

  // Xóa tất cả order items của một order
    public void deleteOrderItemsByOrderId(int orderId) throws DatabaseException {
        String sql = "DELETE FROM order_items WHERE order_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi xóa order items: " + e.getMessage(), e);
        }
    }

    // Hàm tiện ích để map ResultSet thành OrderItem
    private OrderItem mapOrderItem(ResultSet rs) throws SQLException {
        OrderItem item = new OrderItem();
        item.setOrderItemId(rs.getInt("order_item_id"));
        item.setOrderId(rs.getInt("order_id"));
        item.setFoodId(rs.getInt("food_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setPrice(rs.getDouble("price"));
        item.setSubtotal(rs.getDouble("subtotal"));
        item.setCreatedAt(rs.getLong("created_at"));
        return item;
    }
}
