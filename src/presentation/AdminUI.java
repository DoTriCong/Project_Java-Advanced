package presentation;

import model.*;
import service.PCService;
import service.FoodService;
import service.UserService;
import service.BookingService;
import service.OrderService;
import utils.InputHelper;
import exception.*;

import java.util.List;
import java.text.SimpleDateFormat;

// AdminUI - Giao diện quản trị viên
public class AdminUI {
    private static final PCService pcService = new PCService();
    private static final FoodService foodService = new FoodService();
    private static final UserService userService = new UserService();
    private static final BookingService bookingService = new BookingService();
    private static final OrderService orderService = new OrderService();

    public static void displayAdminMenu(int userId) {
        while (true) {
            InputHelper.clearScreen();
            InputHelper.printHeader("MENU QUẢN TRỊ VIÊN");

            System.out.println("\n┌──────────────────────────────────────┐");
            System.out.println("│  1. Quản lý Máy Trạm (PC)            │");
            System.out.println("│  2. Quản lý Thực phẩm/Đồ uống        │");
            System.out.println("│  3. Tạo tài khoản nhân viên          │");
            System.out.println("│  4. Xem danh sách đơn đặt máy        │");
            System.out.println("│  5. Cập nhật trạng thái đơn đặt máy  │");
            System.out.println("│  6. Xem đơn đồ ăn                    │");
            System.out.println("│  7. Xem Thông tin Cá nhân            │");
            System.out.println("│  0. Đăng Xuất                        │");
            System.out.println("└──────────────────────────────────────┘");

            int choice = InputHelper.inputChoice("\nLựa chọn: ");

            switch (choice) {
                case 1:
                    managePCMenu(userId);
                    break;
                case 2:
                    manageFoodMenu(userId);
                    break;
                case 3:
                    createStaffAccount();
                    break;
                case 4:
                    viewAllBookings();
                    break;
                case 5:
                    updateBookingStatus();
                    break;
                case 6:
                    viewFoodOrders();
                    break;
                case 7:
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

    private static void managePCMenu(int userId) {
        while (true) {
            InputHelper.clearScreen();
            InputHelper.printHeader("QUẢN LÝ MÁY TRẠM");

            System.out.println("\n┌─────────────────────────────────────┐");
            System.out.println("│  1. Xem danh sách máy               │");
            System.out.println("│  2. Thêm máy mới                    │");
            System.out.println("│  3. Cập nhật thông tin máy          │");
            System.out.println("│  4. Xóa máy                         │");
            System.out.println("│  0. Quay lại                        │");
            System.out.println("└─────────────────────────────────────┘");

            int choice = InputHelper.inputChoice("\nLựa chọn: ");

            switch (choice) {
                case 1:
                    viewAllPCs();
                    break;
                case 2:
                    addNewPC();
                    break;
                case 3:
                    updatePC();
                    break;
                case 4:
                    deletePC();
                    break;
                case 0:
                    return;
                default:
                    InputHelper.printError("Lựa chọn không hợp lệ!");
                    InputHelper.pause();
            }
        }
    }

    private static void viewAllPCs() {
        try {
            List<PC> pcs = pcService.getAllPCs();

            InputHelper.clearScreen();
            InputHelper.printHeader("DANH SÁCH MÁY TRẠM");

            if (pcs.isEmpty()) {
                InputHelper.printInfo("Chưa có máy trạm nào!");
            } else {
                // Tính toán độ rộng tối đa cho từng cột
                int idWidth = 3, nameWidth = 8, regionWidth = 8, configWidth = 10, priceWidth = 7;
                for (PC pc : pcs) {
                    idWidth = Math.max(idWidth, String.valueOf(pc.getPcId()).length());
                    nameWidth = Math.max(nameWidth, pc.getPcName().length());
                    regionWidth = Math.max(regionWidth, pc.getRegion().length());
                    configWidth = Math.max(configWidth, pc.getConfiguration().length());
                    priceWidth = Math.max(priceWidth, String.format("%.2f", pc.getPricePerHour()).length());
                }
                // Thêm padding
                idWidth += 2; nameWidth += 2; regionWidth += 2; configWidth += 2; priceWidth += 2;
                String format = "│ %" + "-" + idWidth + "s │ %" + "-" + nameWidth + "s │ %" + "-" + regionWidth + "s │ %" + "-" + configWidth + "s │ %" + priceWidth + "s │\n";
                String priceHeader = "Giá/Giờ";
                // In header
                String border = "┌" + repeat("─", idWidth+2) + "┬" + repeat("─", nameWidth+2) + "┬" + repeat("─", regionWidth+2) + "┬" + repeat("─", configWidth+2) + "┬" + repeat("─", priceWidth+2) + "┐";
                String mid =    "├" + repeat("─", idWidth+2) + "┼" + repeat("─", nameWidth+2) + "┼" + repeat("─", regionWidth+2) + "┼" + repeat("─", configWidth+2) + "┼" + repeat("─", priceWidth+2) + "┤";
                String footer = "└" + repeat("─", idWidth+2) + "┴" + repeat("─", nameWidth+2) + "┴" + repeat("─", regionWidth+2) + "┴" + repeat("─", configWidth+2) + "┴" + repeat("─", priceWidth+2) + "┘";
                System.out.println("\n" + border);
                System.out.printf(format, "ID", "Tên Máy", "Khu vực", "Cấu hình", priceHeader);
                System.out.println(mid);
                for (PC pc : pcs) {
                    System.out.printf(format,
                        pc.getPcId(), pc.getPcName(), pc.getRegion(), pc.getConfiguration(), String.format("%.2f", pc.getPricePerHour()));
                }
                System.out.println(footer);
            }

            InputHelper.pause();
        } catch (DatabaseException e) {
            InputHelper.printError("Lỗi lấy danh sách máy: " + e.getMessage());
            InputHelper.pause();
        }
    }

     private static void addNewPC() {
         while (true) {
             InputHelper.clearScreen();
             InputHelper.printHeader("THÊM MÁY TRẠM MỚI");

             // Nhập tên máy
             String pcName = "";
             while (pcName.isEmpty()) {
                 try {
                     pcName = InputHelper.inputNonEmptyString("Tên máy: ");
                 } catch (Exception e) {
                     InputHelper.printError("Tên máy không được để trống!");
                 }
             }

             // Nhập khu vực
             String region = "";
             while (region.isEmpty()) {
                 try {
                     region = InputHelper.inputString("Khu vực (STANDARD/VIP/STREAM_ROOM): ").toUpperCase();
                     if (!region.equals("STANDARD") && !region.equals("VIP") && !region.equals("STREAM_ROOM")) {
                         InputHelper.printError("Khu vực phải là STANDARD, VIP hoặc STREAM_ROOM!");
                         region = "";
                     }
                 } catch (Exception e) {
                     InputHelper.printError("Vui lòng nhập khu vực hợp lệ!");
                 }
             }

             // Nhập cấu hình
             String config = "";
             while (config.isEmpty()) {
                 try {
                     config = InputHelper.inputNonEmptyString("Cấu hình: ");
                 } catch (Exception e) {
                     InputHelper.printError("Cấu hình không được để trống!");
                 }
             }

             // Nhập giá tiền/giờ
             double pricePerHour = 0;
             while (pricePerHour <= 0) {
                 try {
                     pricePerHour = InputHelper.inputPositiveDouble("Giá tiền/giờ: ");
                 } catch (Exception e) {
                     InputHelper.printError("Giá tiền phải lớn hơn 0!");
                 }
             }

             // Thêm máy
             try {
                 pcService.addPC(pcName, region, config, pricePerHour);
                 InputHelper.printSuccess("Thêm máy thành công!");
                 InputHelper.pause();
                 break;
             } catch (DatabaseException e) {
                 InputHelper.printError("Lỗi thêm máy: " + e.getMessage());
                 InputHelper.pause();
             } catch (ValidationException e) {
                 InputHelper.printError("Lỗi: " + e.getMessage());
                 InputHelper.pause();
             }
         }
     }

     private static void updatePC() {
         while (true) {
             InputHelper.clearScreen();
             InputHelper.printHeader("CẬP NHẬT MÁY TRẠM");

             // Nhập ID máy
             int pcId = 0;
             while (pcId <= 0) {
                 try {
                     pcId = InputHelper.inputPositiveInt("ID máy cần cập nhật: ");
                 } catch (Exception e) {
                     InputHelper.printError("ID máy phải lớn hơn 0!");
                 }
             }

             // Nhập tên máy
             String pcName = "";
             while (pcName.isEmpty()) {
                 try {
                     pcName = InputHelper.inputNonEmptyString("Tên máy mới: ");
                 } catch (Exception e) {
                     InputHelper.printError("Tên máy không được để trống!");
                 }
             }

             // Nhập khu vực
             String region = "";
             while (region.isEmpty()) {
                 try {
                     region = InputHelper.inputString("Khu vực mới (STANDARD/VIP/STREAM_ROOM): ").toUpperCase();
                     if (!region.equals("STANDARD") && !region.equals("VIP") && !region.equals("STREAM_ROOM")) {
                         InputHelper.printError("Khu vực phải là STANDARD, VIP hoặc STREAM_ROOM!");
                         region = "";
                     }
                 } catch (Exception e) {
                     InputHelper.printError("Vui lòng nhập khu vực hợp lệ!");
                 }
             }

             // Nhập cấu hình
             String config = "";
             while (config.isEmpty()) {
                 try {
                     config = InputHelper.inputNonEmptyString("Cấu hình mới: ");
                 } catch (Exception e) {
                     InputHelper.printError("Cấu hình không được để trống!");
                 }
             }

             // Nhập giá tiền/giờ
             double pricePerHour = 0;
             while (pricePerHour <= 0) {
                 try {
                     pricePerHour = InputHelper.inputPositiveDouble("Giá tiền/giờ mới: ");
                 } catch (Exception e) {
                     InputHelper.printError("Giá tiền phải lớn hơn 0!");
                 }
             }

             // Cập nhật máy
             try {
                 pcService.updatePC(pcId, pcName, region, config, pricePerHour);
                 InputHelper.printSuccess("Cập nhật máy thành công!");
                 InputHelper.pause();
                 break;
             } catch (DatabaseException | ResourceNotFoundException e) {
                 InputHelper.printError(e.getMessage());
                 InputHelper.pause();
             } catch (ValidationException e) {
                 InputHelper.printError("Lỗi: " + e.getMessage());
                 InputHelper.pause();
             }
         }
     }

    private static void deletePC() {
        while (true) {
            InputHelper.clearScreen();
            InputHelper.printHeader("XÓA MÁY TRẠM");

            // Nhập ID máy
            int pcId = 0;
            while (pcId <= 0) {
                try {
                    pcId = InputHelper.inputPositiveInt("ID máy cần xóa: ");
                } catch (Exception e) {
                    InputHelper.printError("ID máy phải là số nguyên dương!");
                    pcId = 0;
                }
            }

            try {
                // Hiển thị thông tin máy trước khi xóa
                PC pc = pcService.getPCById(pcId);
                System.out.println("\n┌────────────────────────────────────┐");
                System.out.println("│ Thông tin máy cần xóa:             │");
                System.out.println("├────────────────────────────────────┤");
                System.out.printf("│ ID: %d                              │\n", pc.getPcId());
                System.out.printf("│ Tên: %-30s│\n", pc.getPcName());
                System.out.printf("│ Khu vực: %-24s│\n", pc.getRegion());
                System.out.println("└────────────────────────────────────┘");

                // Yêu cầu xác nhận xóa
                if (InputHelper.inputYesNo("\nBạn có chắc chắn muốn xóa máy này không?")) {
                    pcService.deletePC(pcId);
                    InputHelper.printSuccess("Xóa máy thành công!");
                    InputHelper.pause();
                    break;
                } else {
                    InputHelper.printInfo("Hủy bỏ xóa máy.");
                    InputHelper.pause();
                    break;
                }
            } catch (DatabaseException e) {
                InputHelper.printError("Lỗi xóa máy: " + e.getMessage());
                InputHelper.pause();
            } catch (ResourceNotFoundException e) {
                InputHelper.printError("Máy không tồn tại: " + e.getMessage());
                InputHelper.pause();
            }
        }
    }

    private static void manageFoodMenu(int userId) {
        while (true) {
            InputHelper.clearScreen();
            InputHelper.printHeader("QUẢN LÝ THỰC PHẨM/ĐỒ UỐNG");

            System.out.println("\n┌─────────────────────────────────────┐");
            System.out.println("│  1. Xem danh sách thực phẩm         │");
            System.out.println("│  2. Thêm thực phẩm mới              │");
            System.out.println("│  3. Cập nhật thực phẩm              │");
            System.out.println("│  4. Xóa thực phẩm                   │");
            System.out.println("│  0. Quay lại                        │");
            System.out.println("└─────────────────────────────────────┘");

            int choice = InputHelper.inputChoice("\nLựa chọn: ");

            switch (choice) {
                case 1:
                    viewAllFoods();
                    break;
                case 2:
                    addNewFood();
                    break;
                case 3:
                    updateFood();
                    break;
                case 4:
                    deleteFood();
                    break;
                case 0:
                    return;
                default:
                    InputHelper.printError("Lựa chọn không hợp lệ!");
                    InputHelper.pause();
            }
        }
    }

    private static void viewAllFoods() {
        try {
            List<Food> foods = foodService.getAllFoods();

            InputHelper.clearScreen();
            InputHelper.printHeader("DANH SÁCH THỰC PHẨM/ĐỒ UỐNG");

            if (foods.isEmpty()) {
                InputHelper.printInfo("Chưa có thực phẩm nào!");
            } else {
                // Tính toán độ rộng tối đa cho từng cột
                int idWidth = 3, nameWidth = 8, descWidth = 8, priceWidth = 7, stockWidth = 4;
                for (Food food : foods) {
                    idWidth = Math.max(idWidth, String.valueOf(food.getFoodId()).length());
                    nameWidth = Math.max(nameWidth, food.getFoodName().length());
                    descWidth = Math.max(descWidth, food.getDescription().length());
                    priceWidth = Math.max(priceWidth, String.format("%.2f", food.getPrice()).length());
                    stockWidth = Math.max(stockWidth, String.valueOf(food.getStock()).length());
                }
                // Thêm padding
                idWidth += 2; nameWidth += 2; descWidth += 2; priceWidth += 2; stockWidth += 2;
                String format = "│ %" + "-" + idWidth + "s │ %" + "-" + nameWidth + "s │ %" + "-" + descWidth + "s │ %" + priceWidth + "s │ %" + stockWidth + "s │\n";
                // In header
                String border = "┌" + repeat("─", idWidth+2) + "┬" + repeat("─", nameWidth+2) + "┬" + repeat("─", descWidth+2) + "┬" + repeat("─", priceWidth+2) + "┬" + repeat("─", stockWidth+2) + "┐";
                String mid =    "├" + repeat("─", idWidth+2) + "┼" + repeat("─", nameWidth+2) + "┼" + repeat("─", descWidth+2) + "┼" + repeat("─", priceWidth+2) + "┼" + repeat("─", stockWidth+2) + "┤";
                String footer = "└" + repeat("─", idWidth+2) + "┴" + repeat("─", nameWidth+2) + "┴" + repeat("─", descWidth+2) + "┴" + repeat("─", priceWidth+2) + "┴" + repeat("─", stockWidth+2) + "┘";
                System.out.println("\n" + border);
                System.out.printf(format, "ID", "Tên", "Mô tả", "Giá", "Kho");
                System.out.println(mid);
                for (Food food : foods) {
                    System.out.printf(format,
                        food.getFoodId(), food.getFoodName(), food.getDescription(), String.format("%.2f", food.getPrice()), food.getStock());
                }
                System.out.println(footer);
            }

            InputHelper.pause();
        } catch (DatabaseException e) {
            InputHelper.printError("Lỗi lấy danh sách thực phẩm: " + e.getMessage());
            InputHelper.pause();
        }
    }

     private static void addNewFood() {
         while (true) {
             InputHelper.clearScreen();
             InputHelper.printHeader("THÊM THỰC PHẨM MỚI");

             // Nhập tên thực phẩm
             String foodName = "";
             while (foodName.isEmpty()) {
                 try {
                     foodName = InputHelper.inputNonEmptyString("Tên thực phẩm: ");
                 } catch (Exception e) {
                     InputHelper.printError("Tên thực phẩm không được để trống!");
                 }
             }

             // Nhập mô tả
             String description = InputHelper.inputString("Mô tả: ");

             // Nhập giá
             double price = 0;
             while (price <= 0) {
                 try {
                     price = InputHelper.inputPositiveDouble("Giá: ");
                 } catch (Exception e) {
                     InputHelper.printError("Giá phải lớn hơn 0!");
                 }
             }

             // Nhập số lượng tồn kho
             int stock = -1;
             while (stock < 0) {
                 try {
                     stock = InputHelper.inputNonNegativeInt("Số lượng tồn kho: ");
                 } catch (Exception e) {
                     InputHelper.printError("Số lượng phải >= 0!");
                 }
             }

             // Thêm thực phẩm
             try {
                 foodService.addFood(foodName, description, price, stock);
                 InputHelper.printSuccess("Thêm thực phẩm thành công!");
                 InputHelper.pause();
                 break;
             } catch (DatabaseException | ValidationException e) {
                 InputHelper.printError("Lỗi thêm thực phẩm: " + e.getMessage());
                 InputHelper.pause();
             }
         }
     }

     private static void updateFood() {
         while (true) {
             InputHelper.clearScreen();
             InputHelper.printHeader("CẬP NHẬT THỰC PHẨM");

             // Nhập ID thực phẩm
             int foodId = 0;
             while (foodId <= 0) {
                 try {
                     foodId = InputHelper.inputPositiveInt("ID thực phẩm cần cập nhật: ");
                 } catch (Exception e) {
                     InputHelper.printError("ID thực phẩm phải lớn hơn 0!");
                 }
             }

             // Nhập tên mới
             String foodName = "";
             while (foodName.isEmpty()) {
                 try {
                     foodName = InputHelper.inputNonEmptyString("Tên mới: ");
                 } catch (Exception e) {
                     InputHelper.printError("Tên thực phẩm không được để trống!");
                 }
             }

             // Nhập mô tả mới
             String description = InputHelper.inputString("Mô tả mới: ");

             // Nhập giá mới
             double price = 0;
             while (price <= 0) {
                 try {
                     price = InputHelper.inputPositiveDouble("Giá mới: ");
                 } catch (Exception e) {
                     InputHelper.printError("Giá phải lớn hơn 0!");
                 }
             }

             // Nhập số lượng mới
             int stock = -1;
             while (stock < 0) {
                 try {
                     stock = InputHelper.inputNonNegativeInt("Số lượng mới: ");
                 } catch (Exception e) {
                     InputHelper.printError("Số lượng phải >= 0!");
                 }
             }

             // Cập nhật thực phẩm
             try {
                 foodService.updateFood(foodId, foodName, description, price, stock);
                 InputHelper.printSuccess("Cập nhật thực phẩm thành công!");
                 InputHelper.pause();
                 break;
             } catch (DatabaseException | ResourceNotFoundException | ValidationException e) {
                 InputHelper.printError(e.getMessage());
                 InputHelper.pause();
             }
         }
     }

    private static void deleteFood() {
        while (true) {
            InputHelper.clearScreen();
            InputHelper.printHeader("XÓA THỰC PHẨM");

            // Nhập ID thực phẩm
            int foodId = 0;
            while (foodId <= 0) {
                try {
                    foodId = InputHelper.inputPositiveInt("ID thực phẩm cần xóa: ");
                } catch (Exception e) {
                    InputHelper.printError("ID thực phẩm phải là số nguyên dương!");
                    foodId = 0;
                }
            }

            try {
                // Hiển thị thông tin thực phẩm trước khi xóa
                Food food = foodService.getFoodById(foodId);
                System.out.println("\n┌────────────────────────────────────┐");
                System.out.println("│ Thông tin thực phẩm cần xóa:       │");
                System.out.println("├────────────────────────────────────┤");
                System.out.printf("│ ID: %d                              │\n", food.getFoodId());
                System.out.printf("│ Tên: %-30s│\n", food.getFoodName());
                System.out.printf("│ Giá: %.2f                           │\n", food.getPrice());
                System.out.printf("│ Kho: %d                             │\n", food.getStock());
                System.out.println("└────────────────────────────────────┘");

                // Yêu cầu xác nhận xóa
                if (InputHelper.inputYesNo("\nBạn có chắc chắn muốn xóa thực phẩm này không?")) {
                    foodService.deleteFood(foodId);
                    InputHelper.printSuccess("Xóa thực phẩm thành công!");
                    InputHelper.pause();
                    break;
                } else {
                    InputHelper.printInfo("Hủy bỏ xóa thực phẩm.");
                    InputHelper.pause();
                    break;
                }
            } catch (DatabaseException e) {
                InputHelper.printError("Lỗi xóa thực phẩm: " + e.getMessage());
                InputHelper.pause();
            } catch (ResourceNotFoundException e) {
                InputHelper.printError("Thực phẩm không tồn tại: " + e.getMessage());
                InputHelper.pause();
            }
        }
    }

    private static void viewProfile(int userId) {
        try {
            User user = userService.getUserById(userId);

            InputHelper.clearScreen();
            InputHelper.printHeader("THÔNG TIN CÁ NHÂN");

            System.out.println("\nHọ tên: " + user.getFullName());
            System.out.println("Tên đăng nhập: " + user.getUsername());
            System.out.println("Số điện thoại: " + user.getPhoneNumber());
            System.out.println("Vai trò: " + user.getRole());
            System.out.println("Số dư: " + user.getBalance());

            InputHelper.pause();
        } catch (DatabaseException | ResourceNotFoundException e) {
            InputHelper.printError("Lỗi lấy thông tin: " + e.getMessage());
            InputHelper.pause();
        }
    }

    private static void createStaffAccount() {
        createUserAccount("STAFF");
    }


    private static void createUserAccount(String role) {
        while (true) {
            InputHelper.clearScreen();
            InputHelper.printHeader("THÊM TÀI KHOẢN MỚI");

            // Nhập họ tên
            String fullName = "";
            while (fullName.isEmpty()) {
                try {
                    fullName = InputHelper.inputNonEmptyString("Họ tên: ");
                } catch (Exception e) {
                    InputHelper.printError("Họ tên không được để trống!");
                }
            }

            // Nhập tên đăng nhập
            String username = "";
            while (username.isEmpty()) {
                try {
                    username = InputHelper.inputNonEmptyString("Tên đăng nhập: ");
                } catch (Exception e) {
                    InputHelper.printError("Tên đăng nhập không được để trống!");
                }
            }

            // Nhập mật khẩu
            String password = "";
            while (password.isEmpty()) {
                try {
                    password = InputHelper.inputNonEmptyString("Mật khẩu: ");
                } catch (Exception e) {
                    InputHelper.printError("Mật khẩu không được để trống!");
                }
            }

            // Nhập số điện thoại
            String phoneNumber = "";
            while (phoneNumber.isEmpty()) {
                try {
                    phoneNumber = InputHelper.inputNonEmptyString("Số điện thoại: ");
                } catch (Exception e) {
                    InputHelper.printError("Số điện thoại không được để trống!");
                }
            }

            // Thêm tài khoản
            try {
                userService.createUser(username, password, fullName, phoneNumber, role);
                InputHelper.printSuccess("Thêm tài khoản thành công!");
                InputHelper.pause();
                break;
            } catch (DatabaseException e) {
                InputHelper.printError("Lỗi thêm tài khoản: " + e.getMessage());
                InputHelper.pause();
            } catch (ValidationException e) {
                InputHelper.printError("Lỗi: " + e.getMessage());
                InputHelper.pause();
            } catch (AuthenticationException e) {
                InputHelper.printError("Lỗi: " + e.getMessage());
                InputHelper.pause();
            }
        }
    }

    private static void viewAllBookings() {
        try {
            List<Booking> bookings = bookingService.getAllBookings();

            InputHelper.clearScreen();
            InputHelper.printHeader("DANH SÁCH ĐƠN ĐẶT MÁY");

            if (bookings.isEmpty()) {
                InputHelper.printInfo("Chưa có đơn đặt máy nào!");
            } else {
                // Tính toán độ rộng tối đa cho từng cột
                int idWidth = 3, pcIdWidth = 8, userIdWidth = 8, startTimeWidth = 16, endTimeWidth = 16, statusWidth = 10;
                for (Booking booking : bookings) {
                    idWidth = Math.max(idWidth, String.valueOf(booking.getBookingId()).length());
                    pcIdWidth = Math.max(pcIdWidth, String.valueOf(booking.getPcId()).length());
                    userIdWidth = Math.max(userIdWidth, String.valueOf(booking.getUserId()).length());
                    statusWidth = Math.max(statusWidth, booking.getStatus().length());
                }
                // Thêm padding
                idWidth += 2; pcIdWidth += 2; userIdWidth += 2; startTimeWidth += 2; endTimeWidth += 2; statusWidth += 2;
                String format = "│ %" + "-" + idWidth + "s │ %" + "-" + pcIdWidth + "s │ %" + "-" + userIdWidth + "s │ %" + "-" + startTimeWidth + "s │ %" + "-" + endTimeWidth + "s │ %" + statusWidth + "s │\n";
                // In header
                String border = "┌" + repeat("─", idWidth+2) + "┬" + repeat("─", pcIdWidth+2) + "┬" + repeat("─", userIdWidth+2) + "┬" + repeat("─", startTimeWidth+2) + "┬" + repeat("─", endTimeWidth+2) + "┬" + repeat("─", statusWidth+2) + "┐";
                String mid =    "├" + repeat("─", idWidth+2) + "┼" + repeat("─", pcIdWidth+2) + "┼" + repeat("─", userIdWidth+2) + "┼" + repeat("─", startTimeWidth+2) + "┼" + repeat("─", endTimeWidth+2) + "┼" + repeat("─", statusWidth+2) + "┤";
                String footer = "└" + repeat("─", idWidth+2) + "┴" + repeat("─", pcIdWidth+2) + "┴" + repeat("─", userIdWidth+2) + "┴" + repeat("─", startTimeWidth+2) + "┴" + repeat("─", endTimeWidth+2) + "┴" + repeat("─", statusWidth+2) + "┘";
                System.out.println("\n" + border);
                System.out.printf(format, "ID", "ID Máy", "ID Người Dùng", "Bắt đầu", "Kết thúc", "Trạng thái");
                System.out.println(mid);
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
                for (Booking booking : bookings) {
                    System.out.printf(format,
                        booking.getBookingId(), booking.getPcId(), booking.getUserId(), sdf.format(booking.getStartTime()), sdf.format(booking.getEndTime()), booking.getStatus());
                }
                System.out.println(footer);
            }

            InputHelper.pause();
        } catch (DatabaseException e) {
            InputHelper.printError("Lỗi lấy danh sách đơn đặt máy: " + e.getMessage());
            InputHelper.pause();
        }
    }

    private static void updateBookingStatus() {
        while (true) {
            InputHelper.clearScreen();
            InputHelper.printHeader("CẬP NHẬT TRẠNG THÁI ĐƠN ĐẶT MÁY");

            // Nhập ID đơn đặt máy
            int bookingId = 0;
            while (bookingId <= 0) {
                try {
                    bookingId = InputHelper.inputPositiveInt("ID đơn đặt máy cần cập nhật: ");
                } catch (Exception e) {
                    InputHelper.printError("ID đơn đặt máy phải lớn hơn 0!");
                }
            }

            // Nhập trạng thái mới
            String status = "";
            while (status.isEmpty()) {
                try {
                    status = InputHelper.inputString("Trạng thái mới (PENDING/CONFIRMED/IN_SERVICE/COMPLETED/CANCELLED): ").toUpperCase();
                    if (!status.equals("PENDING") && !status.equals("CONFIRMED") && !status.equals("IN_SERVICE") && !status.equals("COMPLETED") && !status.equals("CANCELLED")) {
                        InputHelper.printError("Trạng thái phải là PENDING, CONFIRMED, IN_SERVICE, COMPLETED hoặc CANCELLED!");
                        status = "";
                    }
                } catch (Exception e) {
                    InputHelper.printError("Vui lòng nhập trạng thái hợp lệ!");
                }
            }

            // Cập nhật trạng thái đơn đặt máy
            try {
                bookingService.updateBookingStatus(bookingId, status);
                InputHelper.printSuccess("Cập nhật trạng thái đơn đặt máy thành công!");
                InputHelper.pause();
                break;
            } catch (DatabaseException | ResourceNotFoundException | BusinessLogicException e) {
                InputHelper.printError(e.getMessage());
                InputHelper.pause();
            }
        }
    }

    private static void viewFoodOrders() {
        try {
            List<Order> orders = orderService.getAllOrders();

            InputHelper.clearScreen();
            InputHelper.printHeader("DANH SÁCH ĐƠN ĐẶT THỰC PHẨM");

            if (orders.isEmpty()) {
                InputHelper.printInfo("Chưa có đơn đặt thực phẩm nào!");
            } else {
                System.out.println("\n┌────┬────────┬──────────┬────────┐");
                System.out.println("│ ID │ User   │ Tổng tiền│ Trạng  │");
                System.out.println("├────┼────────┼──────────┼────────┤");

                for (Order order : orders) {
                    System.out.printf("│ %-2d │ %-6d │ %8.0f │ %-6s │\n",
                        order.getOrderId(), order.getUserId(),
                        order.getTotalPrice(), order.getStatus());

                    List<OrderItem> items = orderService.getOrderItems(order.getOrderId());
                    if (!items.isEmpty()) {
                        System.out.println("  Món ăn:");
                        System.out.println("  ┌────┬────────────┬──────────┬────────┐");
                        System.out.println("  │ ID │ Tên/Mô tả  │ SL       │ Tiền   │");
                        System.out.println("  ├────┼────────────┼──────────┼────────┤");

                        for (OrderItem item : items) {
                            System.out.printf("  │ %-2d │ %-10s │ %-8d │ %6.0f │\n",
                                item.getFoodId(), "FID:" + item.getFoodId(),
                                item.getQuantity(), item.getSubtotal());
                        }
                        System.out.println("  └────┴────────────┴──────────┴────────┘");
                    }
                    System.out.println();
                }
                System.out.println("└────┴────────┴──────────┴────────┘");
            }

            InputHelper.pause();
        } catch (DatabaseException e) {
            InputHelper.printError("Lỗi lấy danh sách đơn đặt thực phẩm: " + e.getMessage());
            InputHelper.pause();
        }
    }

    // Helper method for repeat
    private static String repeat(String s, int n) {
        return new String(new char[n]).replace("\0", s);
    }
}
