import presentation.MainMenu;
import utils.DBConnection;
import utils.InputHelper;


public class Main {

    public static void main(String[] args) {
        try {
            InputHelper.printInfo("Đang kết nối đến cơ sở dữ liệu");
            DBConnection.testConnection();

            MainMenu.displayMainMenu();

        } catch (Exception e) {
            InputHelper.printError("Lỗi khởi động ứng dụng: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
