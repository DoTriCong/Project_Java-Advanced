package presentation;

import utils.InputHelper;

// menu chính
public class MainMenu {

    public static void displayMainMenu() {
        while (true) {
            InputHelper.clearScreen();
            InputHelper.printHeader("HỆ THỐNG QUẢN LÝ CYBER CENTER");

            System.out.println("\n┌─────────────────────────────────────┐");
            System.out.println("│  1. Đăng Nhập                       │");
            System.out.println("│  2. Đăng Ký Tài Khoản               │");
            System.out.println("│  0. Thoát                           │");
            System.out.println("└─────────────────────────────────────┘");

            int choice = InputHelper.inputChoice("\nLựa chọn của bạn: ");

            switch (choice) {
                case 1:
                    AuthUI.login();
                    break;
                case 2:
                    AuthUI.register();
                    break;
                case 0:
                    InputHelper.printInfo("Cảm ơn bạn đã sử dụng dịch vụ!");
                    System.exit(0);
                default:
                    InputHelper.printError("Lựa chọn không hợp lệ!");
                    InputHelper.pause();
            }
        }
    }

    public static void displayUserMenu(int userId, String role) {
        while (true) {
            InputHelper.clearScreen();
            InputHelper.printHeader("MENU CHÍNH - ROLE: " + role);

            System.out.println("\n┌─────────────────────────────────────┐");

            switch (role) {
                case "ADMIN":
                    AdminUI.displayAdminMenu(userId);
                    break;
                case "STAFF":
                    StaffUI.displayStaffMenu(userId);
                    break;
                case "CUSTOMER":
                    CustomerUI.displayCustomerMenu(userId);
                    break;
            }

            System.out.println("└─────────────────────────────────────┘");

            int choice = InputHelper.inputChoice("\nLựa chọn của bạn: ");

            if (choice == 0) {
                InputHelper.printInfo("Đã đăng xuất!");
                break;
            }
        }
    }
}
