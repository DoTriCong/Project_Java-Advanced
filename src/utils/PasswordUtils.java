package utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

// PasswordUtils - Hỗ trợ mã hóa và xác thực mật khẩu
public class PasswordUtils {
//  Mã hóa mật khẩu sử dụng SHA-256
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hashedBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Lỗi mã hóa mật khẩu: " + e.getMessage());
        }
    }

    // Xác thực mật khẩu
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        return hashPassword(plainPassword).equals(hashedPassword);
    }

  //  Kiểm tra tính hợp lệ của mật khẩu
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= Constants.MIN_PASSWORD_LENGTH;
    }

    // Kiểm tra tính hợp lệ của số điện thoại
    public static boolean isValidPhoneNumber(String phoneNumber) {
        return phoneNumber != null && phoneNumber.length() >= Constants.MIN_PHONE_LENGTH &&
               phoneNumber.matches("\\d+");
    }
}
