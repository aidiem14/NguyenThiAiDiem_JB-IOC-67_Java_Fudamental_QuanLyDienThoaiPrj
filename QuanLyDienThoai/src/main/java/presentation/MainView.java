package presentation;

import java.util.Scanner;

public class MainView {
    private final Scanner sc = new Scanner(System.in);
    private final ProductView productView = new ProductView();
    private final CustomerView customerView = new CustomerView();
    private final InvoiceView invoiceView = new InvoiceView();

    public void displayMainMenu() {
        while (true) {
            System.out.println("\n========= MENU CHÍNH =========");
            System.out.println("1. Quản lý sản phẩm điện thoại");
            System.out.println("2. Quản lý khách hàng");
            System.out.println("3. Quản lý hóa đơn");
            System.out.println("4. Thống kê doanh thu");
            System.out.println("5. Đăng xuất");
            System.out.println("==============================");
            System.out.print("Nhập lựa chọn: ");

            try {
                int choice = Integer.parseInt(sc.nextLine());

                switch (choice) {
                    case 1:
                        productView.displayMenu();
                        break;
                    case 2:
                        customerView.displayMenu();
                        break;
                    case 3:
                        invoiceView.displayMenu();
                        break;
                    case 4:
                        invoiceView.displayReportMenu();
                        break;
                    case 5:
                        System.out.println("Thông báo: Đang đăng xuất và quay về màn hình bắt đầu...");
                        return;
                    default:
                        System.err.println("Lựa chọn không hợp lệ, vui lòng chọn từ 1 đến 5!");
                }
            } catch (NumberFormatException e) {
                System.err.println("Định dạng không hợp lệ, vui lòng nhập một con số!");
            }
        }
    }
}