package model;

/**
 * Booking entity - Đại diện cho thông tin đặt máy
 */
public class Booking {
    private int bookingId;
    private int userId;               // ID của khách hàng
    private int pcId;                 // ID của máy được đặt
    private long startTime;           // Thời gian bắt đầu (timestamp)
    private long endTime;             // Thời gian kết thúc dự kiến (timestamp)
    private double estimatedPrice;    // Giá dự kiến
    private double actualPrice;       // Giá thực tế
    private String status;            // PENDING, CONFIRMED, IN_SERVICE, COMPLETED, CANCELLED
    private long createdAt;
    private long updatedAt;

    // Constructor không tham số
    public Booking() {
    }

    // Constructor đầy đủ
    public Booking(int bookingId, int userId, int pcId, long startTime, long endTime,
                   double estimatedPrice, double actualPrice, String status,
                   long createdAt, long updatedAt) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.pcId = pcId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.estimatedPrice = estimatedPrice;
        this.actualPrice = actualPrice;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Constructor cho tạo mới
    public Booking(int userId, int pcId, long startTime, long endTime, double estimatedPrice) {
        this.userId = userId;
        this.pcId = pcId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.estimatedPrice = estimatedPrice;
        this.actualPrice = 0;
        this.status = "PENDING";
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    // Getters và Setters
    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getPcId() {
        return pcId;
    }

    public void setPcId(int pcId) {
        this.pcId = pcId;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public double getEstimatedPrice() {
        return estimatedPrice;
    }

    public void setEstimatedPrice(double estimatedPrice) {
        this.estimatedPrice = estimatedPrice;
    }

    public double getActualPrice() {
        return actualPrice;
    }

    public void setActualPrice(double actualPrice) {
        this.actualPrice = actualPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Booking{" +
                "bookingId=" + bookingId +
                ", userId=" + userId +
                ", pcId=" + pcId +
                ", estimatedPrice=" + estimatedPrice +
                ", status='" + status + '\'' +
                '}';
    }
}
