package presentation;

import model.PC;
import model.Food;
import model.Booking;
import model.Order;
import service.PCService;
import service.FoodService;
import service.BookingService;
import service.OrderService;
import service.UserService;
import utils.InputHelper;
import exception.*;

import java.util.List;

// CustomerUI - Giao diện người dùng cho khách hàng
public class CustomerUI {
    private static final PCService pcService = new PCService();
    private static final FoodService foodService = new FoodService();
    private static final BookingService bookingService = new BookingService();
    private static final OrderService orderService = new OrderService();
    private static final UserService userService = new UserService();

    public static void displayCustomerMenu(int userId) {
        while (true) {
            InputHelper.clearScreen();
            InputHelper.printHeader("MENU KHÁCH HÀNG");

            System.out.println("\n┌─────────────────────────────────────┐");
            System.out.println("│  1. Nạp tiền vào tài khoản          │");
            System.out.println("│  2. Xem tài khoản                   │");
            System.out.println("│  3. Đặt máy                         │");
            System.out.println("│  4. Gọi đồ ăn/uống                  │");
            System.out.println("│  5. Xem lịch sử giao dịch           │");
            System.out.println("│  6. Thanh toán đơn hàng             │");
            System.out.println("│  7. Cập nhật thông tin cá nhân      │");
            System.out.println("│  0. Đăng Xuất                       │");
            System.out.println("└─────────────────────────────────────┘");

            int choice = InputHelper.inputChoice("\nLựa chọn: ");

            switch (choice) {
                case 1:
                    deposit(userId);
                    break;
                case 2:
                    viewAccount(userId);
                    break;
                case 3:
                    bookPC(userId);
                    break;
                case 4:
                    orderFood(userId);
                    break;
                case 5:
                    viewTransactionHistory(userId);
                    break;
                case 6:
                    payOrder();
                    break;
                case 7:
                    updateProfile(userId);
                    break;
                case 0:
                    return;
                default:
                    InputHelper.printError("Lựa chọn không hợp lệ!");
                    InputHelper.pause();
            }
        }
    }

    private static void deposit(int userId) {
        while (true) {
            InputHelper.clearScreen();
            InputHelper.printHeader("NẠP TIỀN VÀO TÀI KHOẢN");

            double amount = 0;
            while (amount <= 0) {
                try {
                    amount = InputHelper.inputPositiveDouble("Số tiền cần nạp (đ): ");
                } catch (Exception e) {
                    InputHelper.printError("Số tiền phải lớn hơn 0!");
                    amount = 0;
                }
            }

            try {
                userService.deposit(userId, amount);
                InputHelper.printSuccess("Nạp tiền thành công! Số tiền nạp: " + String.format("%.2f", amount) + " đ");
                InputHelper.pause();
                break;
            } catch (ValidationException | DatabaseException | ResourceNotFoundException e) {
                InputHelper.printError(e.getMessage());
                InputHelper.pause();
            }
        }
    }

    private static void viewAccount(int userId) {
        try {
            var user = userService.getUserById(userId);

            InputHelper.clearScreen();
            InputHelper.printHeader("THÔNG TIN TÀI KHOẢN");

            System.out.println("\nHọ tên: " + user.getFullName());
            System.out.println("Tên đăng nhập: " + user.getUsername());
            System.out.println("Số điện thoại: " + user.getPhoneNumber());
            System.out.println("Số dư tài khoản: " + String.format("%.2f", user.getBalance()) + " đ");

            InputHelper.pause();
        } catch (DatabaseException | ResourceNotFoundException e) {
            InputHelper.printError("Lỗi lấy thông tin: " + e.getMessage());
            InputHelper.pause();
        }
    }

    private static void bookPC(int userId) {
        while (true) {
            try {
                InputHelper.clearScreen();
                InputHelper.printHeader("ĐẶT MÁY TRẠM");

                // Chọn khu vực
                String region = "";
                while (region.isEmpty()) {
                    InputHelper.clearScreen();
                    InputHelper.printHeader("ĐẶT MÁY TRẠM");
                    System.out.println("\nChọn khu vực:");
                    System.out.println("1. STANDARD");
                    System.out.println("2. VIP");
                    System.out.println("3. STREAM_ROOM");
                    System.out.println("0. Hủy");

                    int regionChoice = InputHelper.inputChoice("\nLựa chọn: ");

                    switch (regionChoice) {
                        case 0:
                            InputHelper.printInfo("Đã hủy đặt máy!");
                            InputHelper.pause();
                            return;
                        case 1:
                            region = "STANDARD";
                            break;
                        case 2:
                            region = "VIP";
                            break;
                        case 3:
                            region = "STREAM_ROOM";
                            break;
                        default:
                            InputHelper.printError("Lựa chọn không hợp lệ! Vui lòng chọn 0, 1, 2 hoặc 3.");
                            InputHelper.pause();
                            region = "";
                    }
                }

                List<PC> pcs = pcService.getPCsByRegion(region);

                if (pcs.isEmpty()) {
                    InputHelper.printError("Không có máy nào có sẵn trong khu vực này!");
                    InputHelper.pause();
                    return;
                }

                // Hiển thị danh sách máy trống
                // Tính toán độ rộng tối đa cho từng cột
                int idWidth = 3, nameWidth = 8, configWidth = 12, priceWidth = 7;
                for (PC pc : pcs) {
                    idWidth = Math.max(idWidth, String.valueOf(pc.getPcId()).length());
                    nameWidth = Math.max(nameWidth, pc.getPcName().length());
                    configWidth = Math.max(configWidth, pc.getConfiguration() != null ? pc.getConfiguration().length() : 3);
                    priceWidth = Math.max(priceWidth, String.format("%.2f", pc.getPricePerHour()).length());
                }
                // Thêm padding
                idWidth += 2; nameWidth += 2; configWidth += 2; priceWidth += 2;
                String format = "│ %" + "-" + idWidth + "s │ %" + "-" + nameWidth + "s │ %" + "-" + configWidth + "s │ %" + priceWidth + "s │\n";
                String border = "┌" + repeat("─", idWidth+2) + "┬" + repeat("─", nameWidth+2) + "┬" + repeat("─", configWidth+2) + "┬" + repeat("─", priceWidth+2) + "┐";
                String mid =    "├" + repeat("─", idWidth+2) + "┼" + repeat("─", nameWidth+2) + "┼" + repeat("─", configWidth+2) + "┼" + repeat("─", priceWidth+2) + "┤";
                String footer = "└" + repeat("─", idWidth+2) + "┴" + repeat("─", nameWidth+2) + "┴" + repeat("─", configWidth+2) + "┴" + repeat("─", priceWidth+2) + "┘";
                System.out.println("\n" + border);
                System.out.printf(format, "ID", "Tên Máy", "Cấu hình", "Giá");
                System.out.println(mid);
                for (PC pc : pcs) {
                    System.out.printf(format,
                        pc.getPcId(),
                        pc.getPcName(),
                        pc.getConfiguration() != null ? pc.getConfiguration() : "N/A",
                        String.format("%.2f", pc.getPricePerHour()));
                }
                System.out.println(footer);

                // Nhập thời gian bắt đầu và kết thúc
                System.out.println("\nNhập thời gian đặt máy:");
                long startTime = InputHelper.inputDateTimeWithDate("Thời gian bắt đầu");
                long endTime = -1;

                while (endTime <= startTime) {
                    endTime = InputHelper.inputDateTimeWithDate("Thời gian kết thúc");
                    if (endTime <= startTime) {
                        InputHelper.printError("Thời gian kết thúc phải sau thời gian bắt đầu!");
                    }
                }

                // Lọc máy trống trong khoảng thời gian
                List<PC> availableInTimeRange = pcService.getAvailablePCsInTimeRange(region, startTime, endTime);

                if (availableInTimeRange.isEmpty()) {
                    InputHelper.printError("Không có máy nào trống trong khoảng thời gian này!");
                    InputHelper.pause();
                    return;
                }

                // Hiển thị máy trống trong khoảng thời gian đã chọn
                // Tính toán độ rộng tối đa cho từng cột cho danh sách máy trống theo thời gian
                idWidth = 3; nameWidth = 8; configWidth = 12; priceWidth = 7;
                for (PC pc : availableInTimeRange) {
                    idWidth = Math.max(idWidth, String.valueOf(pc.getPcId()).length());
                    nameWidth = Math.max(nameWidth, pc.getPcName().length());
                    configWidth = Math.max(configWidth, pc.getConfiguration() != null ? pc.getConfiguration().length() : 3);
                    priceWidth = Math.max(priceWidth, String.format("%.2f", pc.getPricePerHour()).length());
                }
                idWidth += 2; nameWidth += 2; configWidth += 2; priceWidth += 2;
                format = "│ %" + "-" + idWidth + "s │ %" + "-" + nameWidth + "s │ %" + "-" + configWidth + "s │ %" + priceWidth + "s │\n";
                border = "┌" + repeat("─", idWidth+2) + "┬" + repeat("─", nameWidth+2) + "┬" + repeat("─", configWidth+2) + "┬" + repeat("─", priceWidth+2) + "┐";
                mid =    "├" + repeat("─", idWidth+2) + "┼" + repeat("─", nameWidth+2) + "┼" + repeat("─", configWidth+2) + "┼" + repeat("─", priceWidth+2) + "┤";
                footer = "└" + repeat("─", idWidth+2) + "┴" + repeat("─", nameWidth+2) + "┴" + repeat("─", configWidth+2) + "┴" + repeat("─", priceWidth+2) + "┘";
                System.out.println("\n" + border);
                System.out.printf(format, "ID", "Tên Máy", "Cấu hình", "Giá");
                System.out.println(mid);
                for (PC pc : availableInTimeRange) {
                    System.out.printf(format,
                        pc.getPcId(),
                        pc.getPcName(),
                        pc.getConfiguration() != null ? pc.getConfiguration() : "N/A",
                        String.format("%.2f", pc.getPricePerHour()));
                }
                System.out.println(footer);

                // Chọn ID máy từ danh sách máy trống
                int pcId = -1;
                while (pcId < 0) {
                    try {
                        pcId = InputHelper.inputNonNegativeInt("Chọn ID máy (0 để hủy): ");

                        if (pcId == 0) {
                            InputHelper.printInfo("Đã hủy đặt máy!");
                            InputHelper.pause();
                            return;
                        }

                        // Kiểm tra ID máy có tồn tại trong danh sách trống không
                        boolean found = false;
                        for (PC pc : availableInTimeRange) {
                            if (pc.getPcId() == pcId) {
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            InputHelper.printError("ID máy không hợp lệ hoặc máy không trống trong khoảng thời gian này!");
                            pcId = -1;
                        }
                    } catch (Exception e) {
                        InputHelper.printError("ID máy phải là số nguyên không âm!");
                        pcId = -1;
                    }
                }


                int bookingId = bookingService.createBooking(userId, pcId, startTime, endTime);
                InputHelper.printSuccess("Đặt máy thành công! Booking ID: " + bookingId);

                // Hỏi xem có muốn đặt đồ ăn không
                if (InputHelper.inputYesNo("\nBạn có muốn đặt đồ ăn/uống kèm theo không?")) {
                    orderFoodForBooking(bookingId, userId);
                }

                InputHelper.pause();
                break;
            } catch (ValidationException | BusinessLogicException | DatabaseException e) {
                InputHelper.printError(e.getMessage());
                InputHelper.pause();
            }
        }
    }

    private static void orderFood(int userId) {
        while (true) {
            InputHelper.clearScreen();
            InputHelper.printHeader("GỌI ĐỒ ĂN/UỐNG");

            // Nhập Booking ID
            int bookingId = 0;
            while (bookingId <= 0) {
                try {
                    bookingId = InputHelper.inputPositiveInt("ID Booking: ");
                } catch (Exception e) {
                    InputHelper.printError("ID Booking phải là số nguyên dương!");
                    bookingId = 0;
                }
            }

            try {
                // Kiểm tra booking có tồn tại và thuộc về user hiện tại
                Booking booking = bookingService.getBookingById(bookingId);
                if (booking.getUserId() != userId) {
                    InputHelper.printError("Bạn không có quyền truy cập booking này!");
                    InputHelper.pause();
                    return;
                }

                // Tạo hoặc lấy order
                Order order;
                try {
                    order = orderService.getOrderByBookingId(bookingId);
                } catch (ResourceNotFoundException e) {
                    int orderId = orderService.createOrder(bookingId, userId);
                    order = orderService.getOrderById(orderId);
                }

                // Hiển thị menu
                List<Food> foods = foodService.getAvailableFoods();

                if (foods.isEmpty()) {
                    InputHelper.printError("Không có thực phẩm nào!");
                    InputHelper.pause();
                    return;
                }

                System.out.println("\nDanh sách thực phẩm:");
                System.out.println("┌────┬─────────────────┬────────────────────────┬───────┬────────┐");
                System.out.println("│ ID │ Tên             │ Mô tả                  │ Giá   │ Tồn kho│");
                System.out.println("├────┼─────────────────┼────────────────────────┼───────┼────────┤");

                for (Food food : foods) {
                    String description = food.getDescription() != null ? food.getDescription() : "N/A";
                    if (description.length() > 22) {
                        description = description.substring(0, 19) + "...";
                    }
                    System.out.printf("│ %-2d │ %-15s │ %-22s │ %6.0f│ %-6d │\n",
                        food.getFoodId(),
                        food.getFoodName().length() > 15 ? food.getFoodName().substring(0, 12) + "..." : food.getFoodName(),
                        description,
                        food.getPrice(),
                        food.getStock());
                }

                System.out.println("└────┴─────────────────┴────────────────────────┴───────┴────────┘");

                boolean addMore = true;
                while (addMore) {
                    int foodId = -1;
                    while (foodId < 0) {
                        try {
                            foodId = InputHelper.inputNonNegativeInt("Chọn ID thực phẩm (0 để kết thúc): ");
                        } catch (Exception e) {
                            InputHelper.printError("ID thực phẩm phải là số nguyên không âm!");
                            foodId = -1;
                        }
                    }

                    if (foodId == 0) {
                        addMore = false;
                    } else {
                        // Kiểm tra ID thực phẩm có hợp lệ không
                        boolean found = false;
                        for (Food food : foods) {
                            if (food.getFoodId() == foodId) {
                                found = true;
                                break;
                            }
                        }

                        if (!found) {
                            InputHelper.printError("ID thực phẩm không hợp lệ! Vui lòng chọn từ danh sách trên.");
                            continue;
                        }

                        boolean added = false;
                        while (!added) {
                            int quantity = 0;
                            while (quantity <= 0) {
                                try {
                                    quantity = InputHelper.inputPositiveInt("Số lượng: ");
                                } catch (Exception e) {
                                    InputHelper.printError("Số lượng phải lớn hơn 0!");
                                    quantity = 0;
                                }
                            }
                            try {
                                orderService.addOrderItem(order.getOrderId(), foodId, quantity);
                                InputHelper.printSuccess("Đã thêm vào đơn hàng!");
                                added = true;
                            } catch (ValidationException | InsufficientStockException | DatabaseException e) {
                                InputHelper.printError(e.getMessage() + " Vui lòng nhập lại số lượng!");
                            }
                        }
                    }
                }

                Order updatedOrder = orderService.getOrderById(order.getOrderId());
                System.out.println("\nTổng tiền: " + String.format("%.2f", updatedOrder.getTotalPrice()));
                InputHelper.pause();
                break;
            } catch (ValidationException | DatabaseException | ResourceNotFoundException e) {
                InputHelper.printError(e.getMessage());
                InputHelper.pause();
            }
        }
    }

    private static void viewTransactionHistory(int userId) {
        try {
            List<Booking> bookings = bookingService.getBookingsByUserId(userId);
            List<Order> orders = orderService.getOrdersByUserId(userId);

            InputHelper.clearScreen();
            InputHelper.printHeader("LỊCH SỬ GIAO DỊCH");

            if (bookings.isEmpty() && orders.isEmpty()) {
                InputHelper.printInfo("Chưa có giao dịch nào!");
                InputHelper.pause();
                return;
            }

            // Tính toán độ rộng cột
            int mauWidth = 5, loaiWidth = 25, soTienWidth = 15, moTaWidth = 35, thoiGianWidth = 20;

            // Kiểm tra độ dài tối đa
            for (Booking booking : bookings) {
                String description = "Đặt máy PC #" + booking.getPcId();
                moTaWidth = Math.max(moTaWidth, description.length());
            }

            for (Order order : orders) {
                String description = "Đơn hàng #" + order.getOrderId() + " - " + order.getStatus();
                moTaWidth = Math.max(moTaWidth, description.length());
            }

            String border = "╔" + repeat("═", mauWidth + 2) + "╦" + repeat("═", loaiWidth + 2) + "╦"
                    + repeat("═", soTienWidth + 2) + "╦" + repeat("═", moTaWidth + 2) + "╦"
                    + repeat("═", thoiGianWidth + 2) + "╗";
            String mid = "╠" + repeat("═", mauWidth + 2) + "╬" + repeat("═", loaiWidth + 2) + "╬"
                    + repeat("═", soTienWidth + 2) + "╬" + repeat("═", moTaWidth + 2) + "╬"
                    + repeat("═", thoiGianWidth + 2) + "╣";
            String footer = "╚" + repeat("═", mauWidth + 2) + "╩" + repeat("═", loaiWidth + 2) + "╩"
                    + repeat("═", soTienWidth + 2) + "╩" + repeat("═", moTaWidth + 2) + "╩"
                    + repeat("═", thoiGianWidth + 2) + "╝";

            String format = "║ %" + mauWidth + "s │ %" + "-" + loaiWidth + "s │ %" + soTienWidth + "s │ %"
                    + "-" + moTaWidth + "s │ %" + "-" + thoiGianWidth + "s ║\n";

            System.out.println("\n" + border);
            System.out.printf(format, "Mã", "Loại giao dịch", "Số tiền", "Mô tả", "Thời gian");
            System.out.println(mid);

            // Hiển thị lịch sử đặt máy
            for (Booking booking : bookings) {
                String startTime = InputHelper.formatDateTime(booking.getStartTime());
                String description = "Đặt máy PC #" + booking.getPcId();
                System.out.printf(format,
                    booking.getBookingId(),
                    "Đặt máy",
                    String.format("%.0f", booking.getEstimatedPrice()),
                    description,
                    startTime);
            }

            // Hiển thị lịch sử đơn hàng
            for (Order order : orders) {
                String createdTime = InputHelper.formatDateTime(order.getCreatedAt());
                String description = "Đơn hàng - " + order.getStatus();
                System.out.printf(format,
                    order.getOrderId(),
                    "Thanh toán đơn đặt",
                    String.format("-%.0f", order.getTotalPrice()),
                    description,
                    createdTime);
            }

            System.out.println(footer);

            InputHelper.pause();
        } catch (DatabaseException e) {
            InputHelper.printError("Lỗi lấy lịch sử giao dịch: " + e.getMessage());
            InputHelper.pause();
        }
    }

    // Helper method để lặp lại ký tự
    private static String repeat(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(s);
        }
        return sb.toString();
    }

    private static void payOrder() {
        while (true) {
            InputHelper.clearScreen();
            InputHelper.printHeader("THANH TOÁN ĐƠN HÀNG");

            // Nhập ID Order
            int orderId = 0;
            while (orderId <= 0) {
                try {
                    orderId = InputHelper.inputPositiveInt("ID Order cần thanh toán: ");
                } catch (Exception e) {
                    InputHelper.printError("ID Order phải là số nguyên dương!");
                    orderId = 0;
                }
            }

            try {
                Order order = orderService.getOrderById(orderId);
                System.out.println("\nThông tin đơn hàng:");
                System.out.println("ID: " + order.getOrderId());
                System.out.println("Tổng tiền: " + String.format("%.2f", order.getTotalPrice()));
                System.out.println("Trạng thái: " + order.getStatus());

                if (InputHelper.inputYesNo("\nXác nhận thanh toán?")) {
                    orderService.payOrder(orderId);
                    InputHelper.printSuccess("Thanh toán thành công!");
                    InputHelper.pause();
                    break;
                } else {
                    InputHelper.printInfo("Đã hủy thanh toán!");
                    InputHelper.pause();
                    break;
                }
            } catch (DatabaseException | ResourceNotFoundException | BusinessLogicException e) {
                InputHelper.printError(e.getMessage());
                InputHelper.pause();
            }
        }
    }

    private static void updateProfile(int userId) {
        while (true) {
            InputHelper.clearScreen();
            InputHelper.printHeader("CẬP NHẬT THÔNG TIN CÁ NHÂN");

            try {
                var user = userService.getUserById(userId);

                System.out.println("\nThông tin hiện tại:");
                System.out.println("Họ tên: " + user.getFullName());
                System.out.println("Số điện thoại: " + user.getPhoneNumber());

                // Nhập tên mới
                String fullName = "";
                while (fullName.isEmpty()) {
                    try {
                        fullName = InputHelper.inputNonEmptyString("\nHọ tên mới: ");
                    } catch (Exception e) {
                        InputHelper.printError("Họ tên không được để trống!");
                    }
                }

                // Nhập số điện thoại mới
                String phone = "";
                while (phone.isEmpty()) {
                    try {
                        phone = InputHelper.inputString("Số điện thoại mới: ");
                        if (!phone.isEmpty() && !phone.matches("\\d{10,11}")) {
                            InputHelper.printError("Số điện thoại phải gồm 10-11 chữ số!");
                            phone = "";
                        }
                    } catch (Exception e) {
                        InputHelper.printError("Vui lòng nhập số điện thoại hợp lệ!");
                    }
                }

                userService.updateProfile(userId, fullName, phone);
                InputHelper.printSuccess("Cập nhật thông tin thành công!");
                InputHelper.pause();
                break;
            } catch (ValidationException | DatabaseException | ResourceNotFoundException e) {
                InputHelper.printError(e.getMessage());
                InputHelper.pause();
            }
        }
    }

    private static void orderFoodForBooking(int bookingId, int userId) {
        try {
            // Tạo hoặc lấy order
            Order order;
            try {
                order = orderService.getOrderByBookingId(bookingId);
            } catch (ResourceNotFoundException e) {
                int orderId = orderService.createOrder(bookingId, userId);
                order = orderService.getOrderById(orderId);
            }

            // Hiển thị menu
            List<Food> foods = foodService.getAvailableFoods();

            if (foods.isEmpty()) {
                InputHelper.printError("Không có thực phẩm nào!");
                return;
            }

            System.out.println("\nDanh sách thực phẩm:");
            System.out.println("┌────┬─────────────────┬────────────────────────┬───────┬────────┐");
            System.out.println("│ ID │ Tên             │ Mô tả                  │ Giá   │ Tồn kho│");
            System.out.println("├────┼─────────────────┼────────────────────────┼───────┼────────┤");

            for (Food food : foods) {
                String description = food.getDescription() != null ? food.getDescription() : "N/A";
                if (description.length() > 22) {
                    description = description.substring(0, 19) + "...";
                }
                System.out.printf("│ %-2d │ %-15s │ %-22s │ %6.0f│ %-6d │\n",
                    food.getFoodId(),
                    food.getFoodName().length() > 15 ? food.getFoodName().substring(0, 12) + "..." : food.getFoodName(),
                    description,
                    food.getPrice(),
                    food.getStock());
            }

            System.out.println("└────┴─────────────────┴────────────────────────┴───────┴────────┘");

            boolean addMore = true;
            while (addMore) {
                int foodId = InputHelper.inputNonNegativeInt("Chọn ID thực phẩm (0 để kết thúc): ");

                if (foodId == 0) {
                    addMore = false;
                } else {
                    int quantity = 0;
                    while (quantity <= 0) {
                        try {
                            quantity = InputHelper.inputPositiveInt("Số lượng: ");
                        } catch (Exception e) {
                            InputHelper.printError("Số lượng phải lớn hơn 0!");
                            quantity = 0;
                        }
                    }
                    try {
                        orderService.addOrderItem(order.getOrderId(), foodId, quantity);
                        InputHelper.printSuccess("Đã thêm vào đơn hàng!");
                    } catch (ValidationException | InsufficientStockException | DatabaseException e) {
                        InputHelper.printError(e.getMessage() + " Vui lòng nhập lại số lượng!");
                    }
                }
            }

            Order updatedOrder = orderService.getOrderById(order.getOrderId());
            System.out.println("\nTổng tiền: " + String.format("%.2f", updatedOrder.getTotalPrice()));
        } catch (ValidationException | DatabaseException | ResourceNotFoundException e) {
            InputHelper.printError(e.getMessage());
        }
    }
}
