package presentation;

import model.Booking;
import model.Order;
import service.BookingService;
import service.OrderService;
import service.UserService;
import utils.InputHelper;
import exception.*;

import java.util.List;

// Giao diện cho nhân viên
public class StaffUI {
    private static final BookingService bookingService = new BookingService();
    private static final OrderService orderService = new OrderService();
    private static final UserService userService = new UserService();

    public static void displayStaffMenu(int userId) {
        while (true) {
            InputHelper.clearScreen();
            InputHelper.printHeader("MENU NHÂN VIÊN");

            System.out.println("\n┌─────────────────────────────────────┐");
            System.out.println("│  1. Xem danh sách đặt máy           │");
            System.out.println("│  2. Xem đơn hàng chờ xử lý          │");
            System.out.println("│  3. Cập nhật trạng thái đặt máy     │");
            System.out.println("│  4. Cập nhật trạng thái đơn hàng    │");
            System.out.println("│  5. Xem thông tin cá nhân           │");
            System.out.println("│  0. Đăng Xuất                       │");
            System.out.println("└─────────────────────────────────────┘");

            int choice = InputHelper.inputChoice("\nLựa chọn: ");

            switch (choice) {
                case 1:
                    viewBookings();
                    break;
                case 2:
                    viewPendingOrders();
                    break;
                case 3:
                    updateBookingStatus();
                    break;
                case 4:
                    updateOrderStatus();
                    break;
                case 5:
                    viewProfile(userId);
                    break;
                case 0:
                    return;
                default:
                    InputHelper.printError("Lựa chọn không hợp lệ!");
                    InputHelper.pause();
            }
        }
    }

    private static void viewBookings() {
        try {
            List<Booking> bookings = bookingService.getAllBookings();

            InputHelper.clearScreen();
            InputHelper.printHeader("DANH SÁCH ĐẶT MÁY");

            if (bookings.isEmpty()) {
                InputHelper.printInfo("Chưa có đặt máy nào!");
            } else {
                System.out.println("\n┌──────┬────────┬────────┬──────────────┐");
                System.out.println("│ ID   │ User   │ PC     │ Trạng thái   │");
                System.out.println("├──────┼────────┼────────┼──────────────┤");

                for (Booking booking : bookings) {
                    System.out.printf("│ %-4d │ %-6d │ %-6d │ %-12s │\n",
                        booking.getBookingId(), booking.getUserId(),
                        booking.getPcId(), booking.getStatus());
                }

                System.out.println("└──────┴────────┴────────┴──────────────┘");
            }

            InputHelper.pause();
        } catch (DatabaseException e) {
            InputHelper.printError("Lỗi lấy danh sách đặt máy: " + e.getMessage());
            InputHelper.pause();
        }
    }

    private static void viewPendingOrders() {
        try {
            List<Order> orders = orderService.getPendingOrders();

            InputHelper.clearScreen();
            InputHelper.printHeader("DANH SÁCH ĐƠN HÀNG CHỜ XỬ LÝ");

            if (orders.isEmpty()) {
                InputHelper.printInfo("Chưa có đơn hàng chờ xử lý!");
            } else {
                System.out.println("\n┌──────┬────────┬──────────────┬──────────────┐");
                System.out.println("│ ID   │ User   │ Tổng tiền    │ Trạng thái   │");
                System.out.println("├──────┼────────┼──────────────┼──────────────┤");

                for (Order order : orders) {
                    System.out.printf("│ %-4d │ %-6d │ %-12.2f │ %-12s │\n",
                        order.getOrderId(), order.getUserId(),
                        order.getTotalPrice(), order.getStatus());
                }

                System.out.println("└──────┴────────┴──────────────┴──────────────┘");
            }

            InputHelper.pause();
        } catch (DatabaseException e) {
            InputHelper.printError("Lỗi lấy danh sách đơn hàng: " + e.getMessage());
            InputHelper.pause();
        }
    }

     private static void updateBookingStatus() {
         while (true) {
             try {
                 InputHelper.clearScreen();
                 InputHelper.printHeader("CẬP NHẬT TRẠNG THÁI ĐẶT MÁY");

                 // Nhập ID booking
                 int bookingId = 0;
                 while (bookingId <= 0) {
                     try {
                         bookingId = InputHelper.inputPositiveInt("ID Booking: ");
                     } catch (Exception e) {
                         InputHelper.printError("ID Booking phải lớn hơn 0!");
                     }
                 }

                 System.out.println("\n1. Xác nhận (PENDING -> CONFIRMED)");
                 System.out.println("2. Bắt đầu phục vụ (CONFIRMED -> IN_SERVICE)");
                 System.out.println("3. Hoàn thành (IN_SERVICE -> COMPLETED)");
                 System.out.println("4. Hủy (CANCELLED)");

                 int action = InputHelper.inputChoice("\nLựa chọn: ");

                 switch (action) {
                     case 1:
                         bookingService.confirmBooking(bookingId);
                         InputHelper.printSuccess("Đã xác nhận!");
                         break;
                     case 2:
                         bookingService.startService(bookingId);
                         InputHelper.printSuccess("Đã bắt đầu phục vụ!");
                         break;
                     case 3:
                         bookingService.completeBooking(bookingId);
                         InputHelper.printSuccess("Đã hoàn thành!");
                         break;
                     case 4:
                         bookingService.cancelBooking(bookingId);
                         InputHelper.printSuccess("Đã hủy!");
                         break;
                     default:
                         InputHelper.printError("Lựa chọn không hợp lệ!");
                 }

                 InputHelper.pause();
                 break;
             } catch (DatabaseException | ResourceNotFoundException e) {
                 InputHelper.printError(e.getMessage());
                 InputHelper.pause();
             } catch (BusinessLogicException e) {
                 throw new RuntimeException(e);
             }
         }
     }

     private static void updateOrderStatus() {
         while (true) {
             try {
                 InputHelper.clearScreen();
                 InputHelper.printHeader("CẬP NHẬT TRẠNG THÁI ĐƠN HÀNG");

                 // Nhập ID order
                 int orderId = 0;
                 while (orderId <= 0) {
                     try {
                         orderId = InputHelper.inputPositiveInt("ID Order: ");
                     } catch (Exception e) {
                         InputHelper.printError("ID Order phải lớn hơn 0!");
                     }
                 }

                 System.out.println("\n1. Xác nhận (PENDING -> CONFIRMED)");
                 System.out.println("2. Bắt đầu chuẩn bị (CONFIRMED -> IN_PREPARATION)");
                 System.out.println("3. Sẵn sàng (IN_PREPARATION -> READY)");
                 System.out.println("4. Hủy (CANCELLED)");

                 int action = InputHelper.inputChoice("\nLựa chọn: ");

                 switch (action) {
                     case 1:
                         orderService.confirmOrder(orderId);
                         InputHelper.printSuccess("Đã xác nhận!");
                         break;
                     case 2:
                         orderService.prepareOrder(orderId);
                         InputHelper.printSuccess("Đã bắt đầu chuẩn bị!");
                         break;
                     case 3:
                         orderService.readyOrder(orderId);
                         InputHelper.printSuccess("Đã sẵn sàng!");
                         break;
                     case 4:
                         orderService.cancelOrder(orderId);
                         InputHelper.printSuccess("Đã hủy!");
                         break;
                     default:
                         InputHelper.printError("Lựa chọn không hợp lệ!");
                 }

                 InputHelper.pause();
                 break;
             } catch (DatabaseException | ResourceNotFoundException | BusinessLogicException e) {
                 InputHelper.printError(e.getMessage());
                 InputHelper.pause();
             }
         }
     }

    private static void viewProfile(int userId) {
        try {
            InputHelper.clearScreen();
            InputHelper.printHeader("THÔNG TIN CÁ NHÂN");

            var user = userService.getUserById(userId);
            System.out.println("\nHọ tên: " + user.getFullName());
            System.out.println("Tên đăng nhập: " + user.getUsername());
            System.out.println("Số điện thoại: " + user.getPhoneNumber());
            System.out.println("Vai trò: " + user.getRole());

            InputHelper.pause();
        } catch (DatabaseException | ResourceNotFoundException e) {
            InputHelper.printError("Lỗi lấy thông tin: " + e.getMessage());
            InputHelper.pause();
        }
    }
}
