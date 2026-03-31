package service;

import model.User;
import dao.UserDAO;
import utils.PasswordUtils;
import utils.Constants;
import exception.*;
import java.util.List;

// Service xử lý logic liên quan đến User
public class UserService {
    private UserDAO userDAO = new UserDAO();

    // Đăng ký tài khoản mới
    public void register(String username, String password, String confirmPassword,
                        String fullName, String phoneNumber, String role)
            throws ValidationException, AuthenticationException, DatabaseException {

        // Kiểm tra validation
        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("Username không được để trống!");
        }

        if (password == null || password.isEmpty()) {
            throw new ValidationException("Mật khẩu không được để trống!");
        }

        if (!password.equals(confirmPassword)) {
            throw new ValidationException("Mật khẩu xác nhận không khớp!");
        }

        if (!PasswordUtils.isValidPassword(password)) {
            throw new ValidationException("Mật khẩu phải có tối thiểu " + Constants.MIN_PASSWORD_LENGTH + " ký tự!");
        }

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new ValidationException("Họ tên không được để trống!");
        }

        if (!PasswordUtils.isValidPhoneNumber(phoneNumber)) {
            throw new ValidationException("Số điện thoại không hợp lệ!");
        }

        // Kiểm tra username có tồn tại không
        try {
            if (userDAO.isUsernameExists(username)) {
                throw new AuthenticationException("Username đã tồn tại!");
            }
        } catch (DatabaseException e) {
            throw e;
        }

        // Tạo user mới
        User newUser = new User(username, PasswordUtils.hashPassword(password), fullName, phoneNumber, role);
        userDAO.addUser(newUser);
    }

    // Tạo tài khoản mới bởi admin (không cần xác nhận mật khẩu)
    public void createUser(String username, String password, String fullName, String phoneNumber, String role)
            throws ValidationException, AuthenticationException, DatabaseException {

        // Kiểm tra validation
        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("Username không được để trống!");
        }

        if (password == null || password.isEmpty()) {
            throw new ValidationException("Mật khẩu không được để trống!");
        }

        if (!PasswordUtils.isValidPassword(password)) {
            throw new ValidationException("Mật khẩu phải có tối thiểu " + Constants.MIN_PASSWORD_LENGTH + " ký tự!");
        }

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new ValidationException("Họ tên không được để trống!");
        }

        if (!PasswordUtils.isValidPhoneNumber(phoneNumber)) {
            throw new ValidationException("Số điện thoại không hợp lệ!");
        }

        // Kiểm tra username có tồn tại không
        try {
            if (userDAO.isUsernameExists(username)) {
                throw new AuthenticationException("Username đã tồn tại!");
            }
        } catch (DatabaseException e) {
            throw e;
        }

        // Tạo user mới
        User newUser = new User(username, PasswordUtils.hashPassword(password), fullName, phoneNumber, role);
        userDAO.addUser(newUser);
    }

    // Đăng nhập
    public User login(String username, String password)
            throws ValidationException, AuthenticationException, DatabaseException {

        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("Username không được để trống!");
        }

        if (password == null || password.isEmpty()) {
            throw new ValidationException("Mật khẩu không được để trống!");
        }

        try {
            User user = userDAO.getUserByUsername(username);

            // Kiểm tra mật khẩu
            if (!PasswordUtils.verifyPassword(password, user.getPassword())) {
                throw new AuthenticationException("Mật khẩu không chính xác!");
            }

            // Kiểm tra trạng thái
            if (!user.getStatus().equals("ACTIVE")) {
                throw new AuthenticationException("Tài khoản đã bị vô hiệu hóa!");
            }

            return user;
        } catch (ResourceNotFoundException e) {
            throw new AuthenticationException("Người dùng không tồn tại!");
        }
    }

    // Lấy tất cả users
    public List<User> getAllUsers() throws DatabaseException {
        return userDAO.getAllUsers();
    }

    // Lấy thông tin người dùng theo ID
    public User getUserById(int userId) throws DatabaseException, ResourceNotFoundException {
        return userDAO.getUserById(userId);
    }

   // Cập nhật thông tin cá nhân (họ tên, số điện thoại)
    public void updateProfile(int userId, String fullName, String phoneNumber)
            throws ValidationException, DatabaseException, ResourceNotFoundException {

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new ValidationException("Họ tên không được để trống!");
        }

        if (!PasswordUtils.isValidPhoneNumber(phoneNumber)) {
            throw new ValidationException("Số điện thoại không hợp lệ!");
        }

        User user = userDAO.getUserById(userId);
        user.setFullName(fullName);
        user.setPhoneNumber(phoneNumber);
        userDAO.updateUser(user);
    }

    // Đổi mật khẩu
    public void changePassword(int userId, String oldPassword, String newPassword, String confirmPassword)
            throws ValidationException, AuthenticationException, DatabaseException, ResourceNotFoundException {

        if (oldPassword == null || oldPassword.isEmpty()) {
            throw new ValidationException("Mật khẩu cũ không được để trống!");
        }

        if (newPassword == null || newPassword.isEmpty()) {
            throw new ValidationException("Mật khẩu mới không được để trống!");
        }

        if (!newPassword.equals(confirmPassword)) {
            throw new ValidationException("Mật khẩu xác nhận không khớp!");
        }

        if (!PasswordUtils.isValidPassword(newPassword)) {
            throw new ValidationException("Mật khẩu phải có tối thiểu " + Constants.MIN_PASSWORD_LENGTH + " ký tự!");
        }

        User user = userDAO.getUserById(userId);

        // Kiểm tra mật khẩu cũ
        if (!PasswordUtils.verifyPassword(oldPassword, user.getPassword())) {
            throw new AuthenticationException("Mật khẩu cũ không chính xác!");
        }

        // Cập nhật mật khẩu mới
        String hashedPassword = PasswordUtils.hashPassword(newPassword);
        userDAO.updatePassword(userId, hashedPassword);
    }

  // Nạp tiền vào tài khoản
    public void deposit(int userId, double amount)
            throws ValidationException, DatabaseException, ResourceNotFoundException {

        if (amount <= 0) {
            throw new ValidationException("Số tiền phải lớn hơn 0!");
        }

        User user = userDAO.getUserById(userId);
        double newBalance = user.getBalance() + amount;
        userDAO.updateBalance(userId, newBalance);
    }

   // Rút tiền từ tài khoản
    public double getBalance(int userId) throws DatabaseException, ResourceNotFoundException {
        User user = userDAO.getUserById(userId);
        return user.getBalance();
    }
}
