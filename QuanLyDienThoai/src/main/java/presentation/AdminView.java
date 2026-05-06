package presentation;

import business.impl.AdminServiceImpl;
import business.interf.IAdminService;
import model.Admin;

import java.util.Scanner;

public class AdminView {
    private final Scanner sc = new Scanner(System.in);
    private final IAdminService adminService = new AdminServiceImpl();
    private final MainView mainView = new MainView();

    public void displayStartMenu() {
        while (true) {
            System.out.println("\n========== HỆ THỐNG QUẢN LÝ CỬA HÀNG ==========");
            System.out.println("1. Đăng nhập Admin");
            System.out.println("2. Thoát");
            System.out.println("===============================================");
            System.out.print("Nhập lựa chọn: ");

            try {
                int choice = Integer.parseInt(sc.nextLine());
                switch (choice) {
                    case 1:
                        handleLogin();
                        break;
                    case 2:
                        System.out.println("Tạm biệt!");
                        System.exit(0);
                    default:
                        System.err.println("Lựa chọn không hợp lệ, vui lòng chọn 1 hoặc 2.");
                }
            } catch (NumberFormatException e) {
                System.err.println("Định dạng không hợp lệ, vui lòng nhập một con số!");
            }
        }
    }

    private void handleLogin() {
        while (true) {
            System.out.println("\n========== ĐĂNG NHẬP QUẢN TRỊ ==========");
            System.out.print("Tài khoản : ");
            String username = sc.nextLine().trim();
            System.out.print("Mật khẩu  : ");
            String password = sc.nextLine().trim();
            System.out.println("========================================");

            Admin admin = adminService.login(username, password);

            if (admin != null) {
                System.out.println("Đăng nhập thành công! Chào mừng " + admin.getUsername() + ".");
                mainView.displayMainMenu();
                return;
            } else {
                System.err.println("Sai tài khoản hoặc mật khẩu. Vui lòng kiểm tra lại!");
                System.out.print("Bạn có muốn thử lại không? (Y/N): ");
                String retry = sc.nextLine();
                if (!retry.equalsIgnoreCase("Y")) {
                    return;
                }
            }
        }
    }
}