package service;

import model.Order;
import model.OrderItem;
import model.Food;
import model.User;
import dao.OrderDAO;
import dao.OrderItemDAO;
import dao.UserDAO;
import dao.FoodDAO;
import exception.*;

import java.util.List;

// OrderService - Xử lý logic liên quan đến Order
public class OrderService {
    private OrderDAO orderDAO = new OrderDAO();
    private OrderItemDAO orderItemDAO = new OrderItemDAO();
    private FoodDAO foodDAO = new FoodDAO();
    private UserDAO userDAO = new UserDAO();
    private FoodService foodService = new FoodService();

    // Tạo order mới khi đặt máy thành công
    public int createOrder(int bookingId, int userId)
            throws ValidationException, DatabaseException, ResourceNotFoundException {

        Order order = new Order(bookingId, userId);
        return orderDAO.addOrder(order);
    }

    // Thêm item vào order
    public void addOrderItem(int orderId, int foodId, int quantity)
            throws ValidationException, InsufficientStockException, DatabaseException, ResourceNotFoundException {

        if (quantity <= 0) {
            throw new ValidationException("Số lượng phải lớn hơn 0!");
        }

        // Lấy thông tin food
        Food food = foodDAO.getFoodById(foodId);

        // Kiểm tra stock
        if (!foodService.hasEnoughStock(foodId, quantity)) {
            throw new InsufficientStockException("Hàng không đủ! Hiện có: " + food.getStock());
        }

        // Tạo order item
        OrderItem item = new OrderItem(orderId, foodId, quantity, food.getPrice());
        orderItemDAO.addOrderItem(item);

        // Cập nhật tổng giá của order
        updateOrderTotal(orderId);
    }

    // Lấy order theo ID
    public Order getOrderById(int orderId) throws DatabaseException, ResourceNotFoundException {
        return orderDAO.getOrderById(orderId);
    }

    // Lấy tất cả orders
    public List<Order> getAllOrders() throws DatabaseException {
        return orderDAO.getAllOrders();
    }

    // Lấy order theo user ID
    public List<Order> getOrdersByUserId(int userId) throws DatabaseException {
        return orderDAO.getOrdersByUserId(userId);
    }

    // Lấy order theo booking ID
    public Order getOrderByBookingId(int bookingId)
            throws DatabaseException, ResourceNotFoundException {
        return orderDAO.getOrderByBookingId(bookingId);
    }

   // Lấy order items của order
    public List<OrderItem> getOrderItems(int orderId) throws DatabaseException {
        return orderItemDAO.getOrderItemsByOrderId(orderId);
    }

    // Cập nhật tổng giá của order
    private void updateOrderTotal(int orderId) throws DatabaseException, ResourceNotFoundException {
        Order order = orderDAO.getOrderById(orderId);
        List<OrderItem> items = orderItemDAO.getOrderItemsByOrderId(orderId);

        double total = 0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }

        order.setTotalPrice(total);
        orderDAO.updateOrder(order);
    }

    // Xác nhận order (Staff)
    public void confirmOrder(int orderId)
            throws DatabaseException, ResourceNotFoundException, BusinessLogicException {

        Order order = orderDAO.getOrderById(orderId);

        if (!order.getStatus().equals("PENDING")) {
            throw new BusinessLogicException("Chỉ có thể xác nhận order ở trạng thái Chờ xác nhận!");
        }

        order.setStatus("CONFIRMED");
        orderDAO.updateOrder(order);
    }

    // Chuẩn bị order (Staff)
    public void prepareOrder(int orderId)
            throws DatabaseException, ResourceNotFoundException, BusinessLogicException {

        Order order = orderDAO.getOrderById(orderId);

        if (!order.getStatus().equals("CONFIRMED")) {
            throw new BusinessLogicException("Chỉ có thể chuẩn bị order đã xác nhận!");
        }

        order.setStatus("IN_PREPARATION");
        orderDAO.updateOrder(order);
    }

    // Hoàn tất order (Staff)
    public void readyOrder(int orderId)
            throws DatabaseException, ResourceNotFoundException, BusinessLogicException {

        Order order = orderDAO.getOrderById(orderId);

        if (!order.getStatus().equals("IN_PREPARATION")) {
            throw new BusinessLogicException("Chỉ có thể hoàn tất order đang chuẩn bị!");
        }

        order.setStatus("READY");
        orderDAO.updateOrder(order);
    }

  // Thanh toán order (Customer)
    public void payOrder(int orderId)
            throws BusinessLogicException, DatabaseException, ResourceNotFoundException {

        Order order = orderDAO.getOrderById(orderId);

        if (order.getStatus().equals("COMPLETED")) {
            throw new BusinessLogicException("Order đã thanh toán rồi!");
        }

        // Kiểm tra balance
        User user = userDAO.getUserById(order.getUserId());

        if (user.getBalance() < order.getTotalPrice()) {
            throw new InsufficientBalanceException("Số dư không đủ! Cần: " + order.getTotalPrice() +
                                                   ", Có: " + user.getBalance());
        }

        // Trừ tiền từ tài khoản
        double newBalance = user.getBalance() - order.getTotalPrice();
        userDAO.updateBalance(order.getUserId(), newBalance);

        // Cập nhật trạng thái order
        order.setStatus("COMPLETED");
        orderDAO.updateOrder(order);

        // Trừ stock của các item
        List<OrderItem> items = orderItemDAO.getOrderItemsByOrderId(orderId);
        for (OrderItem item : items) {
            foodDAO.decreaseStock(item.getFoodId(), item.getQuantity());
        }
    }

  // Huy order (Customer)
    public void cancelOrder(int orderId)
            throws DatabaseException, ResourceNotFoundException, BusinessLogicException {

        Order order = orderDAO.getOrderById(orderId);

        if (order.getStatus().equals("COMPLETED") || order.getStatus().equals("CANCELLED")) {
            throw new BusinessLogicException("Không thể hủy order đã hoàn thành hoặc đã hủy!");
        }

        order.setStatus("CANCELLED");
        orderDAO.updateOrder(order);
    }

    // Lấy order đang chờ xác nhận
    public List<Order> getPendingOrders() throws DatabaseException {
        return orderDAO.getPendingOrders();
    }
}
