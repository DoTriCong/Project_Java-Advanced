package model;

// Lớp OrderItem đại diện cho một món ăn trong đơn hàng
public class OrderItem {
    private int orderItemId;
    private int orderId;              // ID của order
    private int foodId;               // ID của food
    private int quantity;             // Số lượng
    private double price;             // Giá tiền (giá tại thời điểm order)
    private double subtotal;          // Tổng tiền (quantity * price)
    private long createdAt;

    // Constructor không tham số
    public OrderItem() {
    }

    // Constructor đầy đủ
    public OrderItem(int orderItemId, int orderId, int foodId, int quantity,
                     double price, double subtotal, long createdAt) {
        this.orderItemId = orderItemId;
        this.orderId = orderId;
        this.foodId = foodId;
        this.quantity = quantity;
        this.price = price;
        this.subtotal = subtotal;
        this.createdAt = createdAt;
    }

    // Constructor cho tạo mới
    public OrderItem(int orderId, int foodId, int quantity, double price) {
        this.orderId = orderId;
        this.foodId = foodId;
        this.quantity = quantity;
        this.price = price;
        this.subtotal = quantity * price;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters và Setters
    public int getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(int orderItemId) {
        this.orderItemId = orderItemId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getFoodId() {
        return foodId;
    }

    public void setFoodId(int foodId) {
        this.foodId = foodId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.subtotal = quantity * this.price;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
        this.subtotal = this.quantity * price;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "orderItemId=" + orderItemId +
                ", orderId=" + orderId +
                ", foodId=" + foodId +
                ", quantity=" + quantity +
                ", subtotal=" + subtotal +
                '}';
    }
}
