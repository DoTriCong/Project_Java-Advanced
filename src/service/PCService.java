package service;

import model.PC;
import dao.PCDAO;
import exception.*;

import java.util.List;

//xử lý logic liên quan tới pc
public class PCService {
    private PCDAO pcDAO = new PCDAO();

// thêm máy mới
    public void addPC(String pcName, String region, String configuration, double pricePerHour)
            throws ValidationException, DatabaseException {

        if (pcName == null || pcName.trim().isEmpty()) {
            throw new ValidationException("Tên máy không được để trống!");
        }

        if (region == null || region.trim().isEmpty()) {
            throw new ValidationException("Khu vực không được để trống!");
        }

        if (pricePerHour <= 0) {
            throw new ValidationException("Giá phải lớn hơn 0!");
        }

        PC pc = new PC(pcName, region, configuration, pricePerHour);
        pcDAO.addPC(pc);
    }

    // Lấy máy theo ID
    public PC getPCById(int pcId) throws DatabaseException, ResourceNotFoundException {
        return pcDAO.getPCById(pcId);
    }

    // Lấy tất cả máy
    public List<PC> getAllPCs() throws DatabaseException {
        return pcDAO.getAllPCs();
    }

    // Lấy máy có sẵn
    public List<PC> getAvailablePCs() throws DatabaseException {
        return pcDAO.getAvailablePCs();
    }

   // Lấy máy theo khu vực
    public List<PC> getPCsByRegion(String region) throws DatabaseException {
        return pcDAO.getPCsByRegion(region);
    }

   // Cập nhật thông tin máy
    public void updatePC(int pcId, String pcName, String region, String configuration, double pricePerHour)
            throws ValidationException, DatabaseException, ResourceNotFoundException {

        if (pcName == null || pcName.trim().isEmpty()) {
            throw new ValidationException("Tên máy không được để trống!");
        }

        if (region == null || region.trim().isEmpty()) {
            throw new ValidationException("Khu vực không được để trống!");
        }

        if (pricePerHour <= 0) {
            throw new ValidationException("Giá phải lớn hơn 0!");
        }

        PC pc = pcDAO.getPCById(pcId);
        pc.setPcName(pcName);
        pc.setRegion(region);
        pc.setConfiguration(configuration);
        pc.setPricePerHour(pricePerHour);
        pcDAO.updatePC(pc);
    }

    // Cập nhật trạng thái máy
    public void updatePCStatus(int pcId, String status)
            throws ValidationException, DatabaseException, ResourceNotFoundException {

        if (status == null || status.trim().isEmpty()) {
            throw new ValidationException("Trạng thái không được để trống!");
        }

        pcDAO.getPCById(pcId);
        pcDAO.updatePCStatus(pcId, status);
    }

    // Xóa máy
    public void deletePC(int pcId) throws DatabaseException {
        pcDAO.deletePC(pcId);
    }

   // Kiểm tra máy có sẵn hay không
    public boolean isPCAvailable(int pcId) throws DatabaseException, ResourceNotFoundException {
        PC pc = pcDAO.getPCById(pcId);
        return pc.getStatus().equals("AVAILABLE");
    }

    // Lấy máy trống trong khoảng thời gian cụ thể
    public List<PC> getAvailablePCsInTimeRange(String region, long startTime, long endTime)
            throws DatabaseException {
        List<PC> allPCs = getPCsByRegion(region);
        List<PC> availablePCs = new java.util.ArrayList<>();

        for (PC pc : allPCs) {
            // Kiểm tra xem máy có xung đột booking không
            if (!hasConflictBooking(pc.getPcId(), startTime, endTime)) {
                availablePCs.add(pc);
            }
        }

        return availablePCs;
    }

    // Kiểm tra xung đột booking (helper method)
    private boolean hasConflictBooking(int pcId, long startTime, long endTime) throws DatabaseException {
        return new dao.BookingDAO().hasConflict(pcId, startTime, endTime);
    }
}
