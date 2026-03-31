package dao;

import model.User;
import utils.DBConnection;
import utils.PasswordUtils;
import exception.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// UserDAO - Data Access Object cho User
public class UserDAO {

    // Thêm người dùng mới
    public void addUser(User user) throws DatabaseException {
        String sql = "INSERT INTO users (username, password, full_name, phone_number, role, balance, status, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getPhoneNumber());
            stmt.setString(5, user.getRole());
            stmt.setDouble(6, user.getBalance());
            stmt.setString(7, user.getStatus());
            stmt.setLong(8, user.getCreatedAt());
            stmt.setLong(9, user.getUpdatedAt());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi thêm người dùng: " + e.getMessage(), e);
        }
    }

    // Lấy người dùng theo ID
    public User getUserById(int userId) throws DatabaseException, ResourceNotFoundException {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapUser(rs);
            }
            throw new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + userId);
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy thông tin người dùng: " + e.getMessage(), e);
        }
    }

    // Lấy người dùng theo username
    public User getUserByUsername(String username) throws DatabaseException, ResourceNotFoundException {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapUser(rs);
            }
            throw new ResourceNotFoundException("Không tìm thấy người dùng: " + username);
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy thông tin người dùng: " + e.getMessage(), e);
        }
    }

    // Lấy tất cả người dùng
    public List<User> getAllUsers() throws DatabaseException {
        String sql = "SELECT * FROM users";
        List<User> users = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapUser(rs));
            }
            return users;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy danh sách người dùng: " + e.getMessage(), e);
        }
    }

    // Cập nhật thông tin người dùng (không bao gồm mật khẩu)
    public void updateUser(User user) throws DatabaseException {
        String sql = "UPDATE users SET full_name = ?, phone_number = ?, balance = ?, status = ?, updated_at = ? WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getPhoneNumber());
            stmt.setDouble(3, user.getBalance());
            stmt.setString(4, user.getStatus());
            stmt.setLong(5, System.currentTimeMillis());
            stmt.setInt(6, user.getUserId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi cập nhật người dùng: " + e.getMessage(), e);
        }
    }

    // Cập nhật mật khẩu người dùng
    public void updatePassword(int userId, String newPassword) throws DatabaseException {
        String sql = "UPDATE users SET password = ?, updated_at = ? WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newPassword);
            stmt.setLong(2, System.currentTimeMillis());
            stmt.setInt(3, userId);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi cập nhật mật khẩu: " + e.getMessage(), e);
        }
    }

    // Cập nhật số dư người dùng
    public void updateBalance(int userId, double newBalance) throws DatabaseException {
        String sql = "UPDATE users SET balance = ?, updated_at = ? WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, newBalance);
            stmt.setLong(2, System.currentTimeMillis());
            stmt.setInt(3, userId);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi cập nhật số dư: " + e.getMessage(), e);
        }
    }

    // Xóa người dùng
    public void deleteUser(int userId) throws DatabaseException {
        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi xóa người dùng: " + e.getMessage(), e);
        }
    }

    // Kiểm tra nếu username đã tồn tại
    public boolean isUsernameExists(String username) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi kiểm tra username: " + e.getMessage(), e);
        }
    }

    // Map ResultSet thành User object
    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setFullName(rs.getString("full_name"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setRole(rs.getString("role"));
        user.setBalance(rs.getDouble("balance"));
        user.setStatus(rs.getString("status"));
        user.setCreatedAt(rs.getLong("created_at"));
        user.setUpdatedAt(rs.getLong("updated_at"));
        return user;
    }
}
