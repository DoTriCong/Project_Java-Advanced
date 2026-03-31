package utils;

public class Constants {

    // User Roles
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_STAFF = "STAFF";
    public static final String ROLE_CUSTOMER = "CUSTOMER";

    // User Status
    public static final String USER_STATUS_ACTIVE = "ACTIVE";
    public static final String USER_STATUS_INACTIVE = "INACTIVE";

    // PC Status
    public static final String PC_STATUS_AVAILABLE = "AVAILABLE";
    public static final String PC_STATUS_IN_USE = "IN_USE";
    public static final String PC_STATUS_MAINTENANCE = "MAINTENANCE";

    // PC Regions
    public static final String PC_REGION_STANDARD = "STANDARD";
    public static final String PC_REGION_VIP = "VIP";
    public static final String PC_REGION_STREAM_ROOM = "STREAM_ROOM";

    // Booking Status
    public static final String BOOKING_STATUS_PENDING = "PENDING";           // Chờ xác nhận
    public static final String BOOKING_STATUS_CONFIRMED = "CONFIRMED";       // Đã xác nhận
    public static final String BOOKING_STATUS_IN_SERVICE = "IN_SERVICE";     // Đang phục vụ
    public static final String BOOKING_STATUS_COMPLETED = "COMPLETED";       // Đã thanh toán/Hoàn thành
    public static final String BOOKING_STATUS_CANCELLED = "CANCELLED";       // Đã hủy

    // Order Status
    public static final String ORDER_STATUS_PENDING = "PENDING";             // Chờ xác nhận
    public static final String ORDER_STATUS_CONFIRMED = "CONFIRMED";         // Đã xác nhận
    public static final String ORDER_STATUS_IN_PREPARATION = "IN_PREPARATION"; // Đang chuẩn bị
    public static final String ORDER_STATUS_READY = "READY";                 // Sẵn sàng
    public static final String ORDER_STATUS_COMPLETED = "COMPLETED";         // Đã hoàn thành
    public static final String ORDER_STATUS_CANCELLED = "CANCELLED";         // Đã hủy

    // Validation Constants
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MIN_PHONE_LENGTH = 10;
    public static final double INITIAL_BALANCE = 0.0;

    // Messages
    public static final String MSG_SUCCESS = "Thao tác thành công!";
    public static final String MSG_ERROR = "Thao tác thất bại!";
}

