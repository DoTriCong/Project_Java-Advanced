package utils;

import java.util.Scanner;
// InputHelper - Hỗ trợ nhập liệu và hiển thị thông báo
public class InputHelper {
    private static Scanner scanner = new Scanner(System.in);

//Nhập chuỗi
    public static String inputString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

   // Nhập số nguyên
    public static int inputInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println(" Vui lòng nhập một số nguyên hợp lệ!");
            }
        }
    }

   // Nhập số thực
    public static double inputDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println(" Vui lòng nhập một số thực hợp lệ!");
            }
        }
    }


    public static int inputChoice(String prompt) {
        return inputInt(prompt);
    }

    // Nhập xác nhận Y/N
    public static boolean inputYesNo(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("yes")) {
                return true;
            } else if (input.equals("n") || input.equals("no")) {
                return false;
            } else {
                System.out.println(" Vui lòng nhập 'y' hoặc 'n'!");
            }
        }
    }

   // Hiển thị thông báo lỗi
    public static void printError(String message) {
        System.out.println("[ERROR] " + message);
    }
    // Hiển thị thông báo thành công
    public static void printSuccess(String message) {
        System.out.println("[SUCCESS] " + message);
    }

    // Hiển thị thông báo thông tin
    public static void printInfo(String message) {
        System.out.println("ℹ " + message);
    }

    public static void printHeader(String title) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("| " + title);
        System.out.println("=".repeat(50));
    }

    public static void pause() {
        System.out.print("\nNhấn Enter để tiếp tục");
        scanner.nextLine();
    }

    // Xóa màn hình
    public static void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Nhập chuỗi không rỗng
    public static String inputNonEmptyString(String prompt) {
        while (true) {
            String input = inputString(prompt);
            if (input != null && !input.trim().isEmpty()) {
                return input;
            }
            printError("Thông tin không được để trống!");
        }
    }

    // Nhập số thực dương
    public static double inputPositiveDouble(String prompt) {
        while (true) {
            double input = inputDouble(prompt);
            if (input > 0) {
                return input;
            }
            printError("Giá trị phải lớn hơn 0!");
        }
    }

    // Nhập số nguyên dương
    public static int inputPositiveInt(String prompt) {
        while (true) {
            int input = inputInt(prompt);
            if (input > 0) {
                return input;
            }
            printError("Giá trị phải lớn hơn 0!");
        }
    }

    // Nhập số nguyên không âm
    public static int inputNonNegativeInt(String prompt) {
        while (true) {
            int input = inputInt(prompt);
            if (input >= 0) {
                return input;
            }
            printError("Giá trị phải lớn hơn hoặc bằng 0!");
        }
    }

    // Nhập thời gian theo định dạng (HH:mm)
    public static long inputDateTime(String prompt) {
        while (true) {
            try {
                System.out.print(prompt + " (HH:mm): ");
                String input = scanner.nextLine().trim();

                String[] parts = input.split(":");
                if (parts.length != 2) {
                    printError("Định dạng không đúng! Vui lòng nhập theo HH:mm (ví dụ: 14:30)");
                    continue;
                }

                int hours = Integer.parseInt(parts[0]);
                int minutes = Integer.parseInt(parts[1]);

                if (hours < 0 || hours > 23 || minutes < 0 || minutes > 59) {
                    printError("Giờ phải từ 0-23, phút phải từ 0-59!");
                    continue;
                }

                // Tính toán timestamp từ hôm nay
                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.set(java.util.Calendar.HOUR_OF_DAY, hours);
                cal.set(java.util.Calendar.MINUTE, minutes);
                cal.set(java.util.Calendar.SECOND, 0);
                cal.set(java.util.Calendar.MILLISECOND, 0);

                return cal.getTimeInMillis();
            } catch (NumberFormatException e) {
                printError("Vui lòng nhập số hợp lệ!");
            }
        }
    }

    // Nhập ngày giờ theo định dạng (YYYY-MM-DD HH:mm)
    public static long inputDateTimeWithDate(String prompt) {
        while (true) {
            try {
                System.out.print(prompt + " (YYYY-MM-DD HH:mm): ");
                String input = scanner.nextLine().trim();

                String[] dateTimeParts = input.split(" ");
                if (dateTimeParts.length != 2) {
                    printError("Định dạng không đúng! Vui lòng nhập theo YYYY-MM-DD HH:mm (ví dụ: 2026-03-31 14:30)");
                    continue;
                }

                String[] dateParts = dateTimeParts[0].split("-");
                String[] timeParts = dateTimeParts[1].split(":");

                if (dateParts.length != 3 || timeParts.length != 2) {
                    printError("Định dạng không đúng! Vui lòng nhập theo YYYY-MM-DD HH:mm");
                    continue;
                }

                int year = Integer.parseInt(dateParts[0]);
                int month = Integer.parseInt(dateParts[1]);
                int day = Integer.parseInt(dateParts[2]);
                int hours = Integer.parseInt(timeParts[0]);
                int minutes = Integer.parseInt(timeParts[1]);

                if (month < 1 || month > 12 || day < 1 || day > 31) {
                    printError("Ngày/tháng không hợp lệ!");
                    continue;
                }

                if (hours < 0 || hours > 23 || minutes < 0 || minutes > 59) {
                    printError("Giờ phải từ 0-23, phút phải từ 0-59!");
                    continue;
                }

                // Tính toán timestamp
                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.set(year, month - 1, day, hours, minutes, 0);
                cal.set(java.util.Calendar.MILLISECOND, 0);

                return cal.getTimeInMillis();
            } catch (NumberFormatException e) {
                printError("Vui lòng nhập số hợp lệ!");
            }
        }
    }

    // Format timestamp thành chuỗi ngày giờ
    public static String formatDateTime(long timestamp) {
        java.util.Date date = new java.util.Date(timestamp);
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm");
        return sdf.format(date);
    }
}
