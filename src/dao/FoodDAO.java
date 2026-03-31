package dao;

import model.Food;
import utils.DBConnection;
import exception.DatabaseException;
import exception.ResourceNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// FoodDAO - Data Access Object cho Food
public class FoodDAO {

    // Thêm thực phẩm mới
    public void addFood(Food food) throws DatabaseException {
        String sql = "INSERT INTO foods (food_name, description, price, stock, status, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, food.getFoodName());
            stmt.setString(2, food.getDescription());
            stmt.setDouble(3, food.getPrice());
            stmt.setInt(4, food.getStock());
            stmt.setString(5, food.getStatus());
            stmt.setLong(6, food.getCreatedAt());
            stmt.setLong(7, food.getUpdatedAt());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi thêm thực phẩm: " + e.getMessage(), e);
        }
    }

    // Lấy thực phẩm theo ID
    public Food getFoodById(int foodId) throws DatabaseException, ResourceNotFoundException {
        String sql = "SELECT * FROM foods WHERE food_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, foodId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapFood(rs);
            }
            throw new ResourceNotFoundException("Không tìm thấy thực phẩm với ID: " + foodId);
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy thực phẩm: " + e.getMessage(), e);
        }
    }

    // Lấy tất cả thực phẩm
    public List<Food> getAllFoods() throws DatabaseException {
        String sql = "SELECT * FROM foods";
        List<Food> foods = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                foods.add(mapFood(rs));
            }
            return foods;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy danh sách thực phẩm: " + e.getMessage(), e);
        }
    }

    // Lấy thực phẩm có sẵn (status = 'AVAILABLE')
    public List<Food> getAvailableFoods() throws DatabaseException {
        String sql = "SELECT * FROM foods WHERE status = 'AVAILABLE'";
        List<Food> foods = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                foods.add(mapFood(rs));
            }
            return foods;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy thực phẩm có sẵn: " + e.getMessage(), e);
        }
    }

   // Cập nhật thông tin thực phẩm
    public void updateFood(Food food) throws DatabaseException {
        String sql = "UPDATE foods SET food_name = ?, description = ?, price = ?, stock = ?, status = ?, updated_at = ? WHERE food_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, food.getFoodName());
            stmt.setString(2, food.getDescription());
            stmt.setDouble(3, food.getPrice());
            stmt.setInt(4, food.getStock());
            stmt.setString(5, food.getStatus());
            stmt.setLong(6, System.currentTimeMillis());
            stmt.setInt(7, food.getFoodId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi cập nhật thực phẩm: " + e.getMessage(), e);
        }
    }

    // Cập nhật stock
    public void updateStock(int foodId, int newStock) throws DatabaseException {
        String sql = "UPDATE foods SET stock = ?, updated_at = ? WHERE food_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, newStock);
            stmt.setLong(2, System.currentTimeMillis());
            stmt.setInt(3, foodId);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi cập nhật kho: " + e.getMessage(), e);
        }
    }

    // Giảm stock sau khi order
    public void decreaseStock(int foodId, int quantity) throws DatabaseException {
        String sql = "UPDATE foods SET stock = stock - ?, updated_at = ? WHERE food_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantity);
            stmt.setLong(2, System.currentTimeMillis());
            stmt.setInt(3, foodId);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi giảm kho: " + e.getMessage(), e);
        }
    }

    // Xóa thực phẩm
    public void deleteFood(int foodId) throws DatabaseException {
        String sql = "DELETE FROM foods WHERE food_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, foodId);
            int rows = stmt.executeUpdate();
            if (rows == 0) {
                throw new DatabaseException("Không tìm thấy thực phẩm với ID: " + foodId);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi xóa thực phẩm: " + e.getMessage(), e);
        }
    }

    // Map ResultSet thành Food object
    private Food mapFood(ResultSet rs) throws SQLException {
        Food food = new Food();
        food.setFoodId(rs.getInt("food_id"));
        food.setFoodName(rs.getString("food_name"));
        food.setDescription(rs.getString("description"));
        food.setPrice(rs.getDouble("price"));
        food.setStock(rs.getInt("stock"));
        food.setStatus(rs.getString("status"));
        food.setCreatedAt(rs.getLong("created_at"));
        food.setUpdatedAt(rs.getLong("updated_at"));
        return food;
    }
}
