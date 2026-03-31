package model;

// Lớp Order đại diện cho một đơn hàng đặt tại quán net
public class Order {
    private int orderId;
    private int bookingId;            // ID của booking liên quan
    private int userId;               // ID của khách hàng
    private double totalPrice;        // Tổng giá tiền
    private String status;            // PENDING, CONFIRMED, IN_PREPARATION, READY, COMPLETED, CANCELLED
    private long createdAt;
    private long updatedAt;

    // Constructor không tham số
    public Order() {
    }

    // Constructor đầy đủ
    public Order(int orderId, int bookingId, int userId, double totalPrice,
                 String status, long createdAt, long updatedAt) {
        this.orderId = orderId;
        this.bookingId = bookingId;
        this.userId = userId;
        this.totalPrice = totalPrice;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Constructor cho tạo mới
    public Order(int bookingId, int userId) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.totalPrice = 0;
        this.status = "PENDING";
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    // Getters và Setters
    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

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

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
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
        return "Order{" +
                "orderId=" + orderId +
                ", bookingId=" + bookingId +
                ", userId=" + userId +
                ", totalPrice=" + totalPrice +
                ", status='" + status + '\'' +
                '}';
    }
}
