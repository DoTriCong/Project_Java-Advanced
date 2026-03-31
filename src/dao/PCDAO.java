package dao;

import model.PC;
import utils.DBConnection;
import exception.DatabaseException;
import exception.ResourceNotFoundException;
import utils.InputHelper;

import java.util.Scanner;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// PCDAO - Data Access Object cho PC
public class PCDAO {

    // Thêm máy trạm mới
    public void addPC(PC pc) throws DatabaseException {
        String sql = "INSERT INTO pcs (pc_name, region, configuration, price_per_hour, status, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pc.getPcName());
            stmt.setString(2, pc.getRegion());
            stmt.setString(3, pc.getConfiguration());
            stmt.setDouble(4, pc.getPricePerHour());
            stmt.setString(5, pc.getStatus());
            stmt.setLong(6, pc.getCreatedAt());
            stmt.setLong(7, pc.getUpdatedAt());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi thêm máy trạm: " + e.getMessage(), e);
        }
    }

   // Lấy máy trạm theo ID
    public PC getPCById(int pcId) throws DatabaseException, ResourceNotFoundException {
        String sql = "SELECT * FROM pcs WHERE pc_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, pcId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapPC(rs);
            }
            throw new ResourceNotFoundException("Không tìm thấy máy trạm với ID: " + pcId);
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy máy trạm: " + e.getMessage(), e);
        }
    }

   // Lấy tất cả máy trạm
    public List<PC> getAllPCs() throws DatabaseException {
        String sql = "SELECT * FROM pcs";
        List<PC> pcs = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                pcs.add(mapPC(rs));
            }
            return pcs;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy danh sách máy trạm: " + e.getMessage(), e);
        }
    }

    // Lấy máy trạm có sẵn
    public List<PC> getAvailablePCs() throws DatabaseException {
        String sql = "SELECT * FROM pcs WHERE status = 'AVAILABLE'";
        List<PC> pcs = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                pcs.add(mapPC(rs));
            }
            return pcs;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy máy trạm có sẵn: " + e.getMessage(), e);
        }
    }

    // Lấy máy trạm theo khu vực
    public List<PC> getPCsByRegion(String region) throws DatabaseException {
        String sql = "SELECT * FROM pcs WHERE region = ? AND status = 'AVAILABLE'";
        List<PC> pcs = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, region);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                pcs.add(mapPC(rs));
            }
            return pcs;
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi lấy máy trạm theo khu vực: " + e.getMessage(), e);
        }
    }

    // Cập nhật thông tin máy trạm
    public void updatePC(PC pc) throws DatabaseException {
        String sql = "UPDATE pcs SET pc_name = ?, region = ?, configuration = ?, price_per_hour = ?, status = ?, updated_at = ? WHERE pc_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pc.getPcName());
            stmt.setString(2, pc.getRegion());
            stmt.setString(3, pc.getConfiguration());
            stmt.setDouble(4, pc.getPricePerHour());
            stmt.setString(5, pc.getStatus());
            stmt.setLong(6, System.currentTimeMillis());
            stmt.setInt(7, pc.getPcId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi cập nhật máy trạm: " + e.getMessage(), e);
        }
    }

   // Cập nhật trạng thái máy trạm
    public void updatePCStatus(int pcId, String status) throws DatabaseException {
        String sql = "UPDATE pcs SET status = ?, updated_at = ? WHERE pc_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setLong(2, System.currentTimeMillis());
            stmt.setInt(3, pcId);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Lỗi cập nhật trạng thái máy: " + e.getMessage(), e);
        }
    }

   // Xóa máy trạm
   public void deletePC(int pcId) throws DatabaseException {
       String sql = "DELETE FROM pcs WHERE pc_id = ?";
       try (Connection conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

           stmt.setInt(1, pcId);
           int rows = stmt.executeUpdate();

           if (rows == 0) {
               throw new DatabaseException("Không tìm thấy máy trạm với ID: " + pcId);
           }
       } catch (SQLException e) {
           throw new DatabaseException("Lỗi xóa máy trạm: " + e.getMessage(), e);
       }
   }




    // Chuyển đổi ResultSet thành đối tượng PC
    private PC mapPC(ResultSet rs) throws SQLException {
        PC pc = new PC();
        pc.setPcId(rs.getInt("pc_id"));
        pc.setPcName(rs.getString("pc_name"));
        pc.setRegion(rs.getString("region"));
        pc.setConfiguration(rs.getString("configuration"));
        pc.setPricePerHour(rs.getDouble("price_per_hour"));
        pc.setStatus(rs.getString("status"));
        pc.setCreatedAt(rs.getLong("created_at"));
        pc.setUpdatedAt(rs.getLong("updated_at"));
        return pc;
    }
}
