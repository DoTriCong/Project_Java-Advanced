package presentation;

import model.User;
import service.UserService;
import utils.InputHelper;
import utils.Constants;
import exception.*;

// AuthUI - Xử lý giao diện liên quan đến đăng nhập và đăng ký
public class AuthUI {
    private static final UserService userService = new UserService();

   //Màn hình đăng nhập
     public static void login() {
         InputHelper.clearScreen();
         InputHelper.printHeader("ĐĂNG NHẬP HỆ THỐNG");

         while (true) {
             try {
                 String username = InputHelper.inputNonEmptyString("Tên đăng nhập: ");
                 String password = InputHelper.inputString("Mật khẩu: ");

                 User user = userService.login(username, password);

                 InputHelper.printSuccess("Đăng nhập thành công!");
                 InputHelper.pause();

                 // Chuyển đến menu theo role
                 MainMenu.displayUserMenu(user.getUserId(), user.getRole());
                 break;

             } catch (ValidationException | AuthenticationException e) {
                 InputHelper.printError(e.getMessage() + " Vui lòng thử lại.");
                 InputHelper.pause();
                 InputHelper.clearScreen();
                 InputHelper.printHeader("ĐĂNG NHẬP HỆ THỐNG");
             } catch (DatabaseException e) {
                 InputHelper.printError("Lỗi cơ sở dữ liệu: " + e.getMessage());
                 InputHelper.pause();
                 InputHelper.clearScreen();
                 InputHelper.printHeader("ĐĂNG NHẬP HỆ THỐNG");
             }
         }
     }

   // Màn hình đăng kí
     public static void register() {
         InputHelper.clearScreen();
         InputHelper.printHeader("ĐĂNG KÝ TÀI KHOẢN KHÁCH HÀNG");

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
                 password = InputHelper.inputString("Mật khẩu (tối thiểu 6 ký tự): ");
                 if (password.length() < 6) {
                     InputHelper.printError("Mật khẩu phải có tối thiểu 6 ký tự!");
                     password = "";
                 }
             } catch (Exception e) {
                 InputHelper.printError("Vui lòng nhập mật khẩu hợp lệ!");
             }
         }

         // Nhập xác nhận mật khẩu
         String confirmPassword = "";
         while (!confirmPassword.equals(password)) {
             confirmPassword = InputHelper.inputString("Xác nhận mật khẩu: ");
             if (!confirmPassword.equals(password)) {
                 InputHelper.printError("Mật khẩu xác nhận không khớp! Vui lòng nhập lại.");
             }
         }

         // Nhập họ tên
         String fullName = "";
         while (fullName.isEmpty()) {
             try {
                 fullName = InputHelper.inputNonEmptyString("Họ tên: ");
             } catch (Exception e) {
                 InputHelper.printError("Họ tên không được để trống!");
             }
         }

         // Nhập số điện thoại
         String phoneNumber = "";
         while (phoneNumber.isEmpty()) {
             try {
                 phoneNumber = InputHelper.inputString("Số điện thoại: ");
                 if (!phoneNumber.matches("\\d{10,11}")) {
                     InputHelper.printError("Số điện thoại phải gồm 10-11 chữ số!");
                     phoneNumber = "";
                 }
             } catch (Exception e) {
                 InputHelper.printError("Vui lòng nhập số điện thoại hợp lệ!");
             }
         }

         // Đăng ký với dữ liệu đã nhập
         try {
             String role = Constants.ROLE_CUSTOMER;
             userService.register(username, password, confirmPassword, fullName, phoneNumber, role);
             InputHelper.printSuccess("Đăng ký thành công! Vui lòng đăng nhập.");
             InputHelper.pause();
         } catch (ValidationException | AuthenticationException e) {
             InputHelper.printError(e.getMessage());
             InputHelper.pause();
             register(); // Gọi lại hàm register để nhập lại từ đầu
         } catch (DatabaseException e) {
             InputHelper.printError("Lỗi cơ sở dữ liệu: " + e.getMessage());
             InputHelper.pause();
             register(); // Gọi lại hàm register để nhập lại từ đầu
         }
     }
}
