package service;

import model.Booking;
import model.PC;
import dao.BookingDAO;
import dao.PCDAO;
import exception.*;

import java.util.List;

public class BookingService {
    private BookingDAO bookingDAO = new BookingDAO();
    private PCDAO pcDAO = new PCDAO();
    private PCService pcService = new PCService();

    // Tạo booking mới (User)
    public int createBooking(int userId, int pcId, long startTime, long endTime)
            throws ValidationException, PCNotAvailableException, BusinessLogicException, DatabaseException {

        if (startTime >= endTime) {
            throw new ValidationException("Thời gian kết thúc phải sau thời gian bắt đầu!");
        }

        PC pc;
        try {
            pc = pcDAO.getPCById(pcId);
        } catch (ResourceNotFoundException e) {
            throw new PCNotAvailableException("Máy không tồn tại!");
        }

        if (!pc.getStatus().equals("AVAILABLE")) {
            throw new PCNotAvailableException("Máy đang không sẵn sàng!");
        }

        if (bookingDAO.hasConflict(pcId, startTime, endTime)) {
            throw new PCNotAvailableException("Máy đã được đặt trong khung giờ này!");
        }

        long duration = (endTime - startTime) / 3600000;
        double estimatedPrice = duration * pc.getPricePerHour();

        Booking booking = new Booking(userId, pcId, startTime, endTime, estimatedPrice);
        return bookingDAO.addBooking(booking);
    }

    public Booking getBookingById(int bookingId) throws DatabaseException, ResourceNotFoundException {
        return bookingDAO.getBookingById(bookingId);
    }

    public List<Booking> getAllBookings() throws DatabaseException {
        return bookingDAO.getAllBookings();
    }

    public List<Booking> getBookingsByUserId(int userId) throws DatabaseException {
        return bookingDAO.getBookingsByUserId(userId);
    }

    public List<Booking> getBookingsByPCId(int pcId) throws DatabaseException {
        return bookingDAO.getBookingsByPCId(pcId);
    }

    // Xác nhận booking (Staff)
    public void confirmBooking(int bookingId)
            throws DatabaseException, ResourceNotFoundException, BusinessLogicException {

        Booking booking = bookingDAO.getBookingById(bookingId);

        if (!booking.getStatus().equals("PENDING")) {
            throw new BusinessLogicException("Chỉ có thể xác nhận booking ở trạng thái Chờ xác nhận!");
        }

        booking.setStatus("CONFIRMED");
        bookingDAO.updateBooking(booking);
    }

    // Bắt đầu sử dụng PC (Staff)
    public void startService(int bookingId)
            throws DatabaseException, ResourceNotFoundException, BusinessLogicException {

        Booking booking = bookingDAO.getBookingById(bookingId);

        if (!booking.getStatus().equals("CONFIRMED")) {
            throw new BusinessLogicException("Chỉ có thể bắt đầu phục vụ booking đã xác nhận!");
        }

        booking.setStatus("IN_SERVICE");
        bookingDAO.updateBooking(booking);

        // gọi DAO, không cần catch SQLException nữa
        pcDAO.updatePCStatus(booking.getPcId(), "IN_USE");
    }

    // Hoàn thành booking (Staff)
    public void completeBooking(int bookingId)
            throws DatabaseException, ResourceNotFoundException, BusinessLogicException {

        Booking booking = bookingDAO.getBookingById(bookingId);

        if (!booking.getStatus().equals("IN_SERVICE")) {
            throw new BusinessLogicException("Chỉ có thể hoàn thành booking đang phục vụ!");
        }

        long endTime = System.currentTimeMillis();
        long duration = (endTime - booking.getStartTime()) / 3600000;

        PC pc = pcDAO.getPCById(booking.getPcId());
        double actualPrice = duration * pc.getPricePerHour();

        booking.setStatus("COMPLETED");
        booking.setActualPrice(actualPrice);
        booking.setEndTime(endTime);
        bookingDAO.updateBooking(booking);

        // gọi DAO, không cần catch SQLException nữa
        pcDAO.updatePCStatus(booking.getPcId(), "AVAILABLE");
    }

    // Hủy booking (User)
    public void cancelBooking(int bookingId)
            throws DatabaseException, ResourceNotFoundException, BusinessLogicException {

        Booking booking = bookingDAO.getBookingById(bookingId);

        if (booking.getStatus().equals("COMPLETED") || booking.getStatus().equals("CANCELLED")) {
            throw new BusinessLogicException("Không thể hủy booking đã hoàn thành hoặc đã hủy!");
        }

        booking.setStatus("CANCELLED");
        bookingDAO.updateBooking(booking);
    }

    public boolean hasConflict(int pcId, long startTime, long endTime) throws DatabaseException {
        return bookingDAO.hasConflict(pcId, startTime, endTime);
    }

    public void updateBookingStatus(int bookingId, String status)
            throws DatabaseException, ResourceNotFoundException, BusinessLogicException {

        Booking booking = bookingDAO.getBookingById(bookingId);

        // Validate status
        if (!status.equals("PENDING") && !status.equals("CONFIRMED") && !status.equals("IN_SERVICE") && !status.equals("COMPLETED") && !status.equals("CANCELLED")) {
            throw new BusinessLogicException("Trạng thái không hợp lệ!");
        }

        booking.setStatus(status);
        bookingDAO.updateBooking(booking);
    }
}
