package presentation;

import business.impl.InvoiceServiceImpl;
import business.impl.ProductServiceImpl;
import business.impl.CustomerServiceImpl;
import business.interf.IInvoiceService;
import business.interf.IProductService;
import business.interf.ICustomerService;
import model.Invoice;
import model.InvoiceDetails;
import model.Product;
import model.Customer;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class InvoiceView {
    private final IInvoiceService invoiceService = new InvoiceServiceImpl();
    private final IProductService productService = new ProductServiceImpl();
    private final ICustomerService customerService = new CustomerServiceImpl();
    private final Scanner sc = new Scanner(System.in);

    public void displayMenu() {
        while (true) {
            System.out.println("\n========= QUẢN LÝ HÓA ĐƠN =========");
            System.out.println("1. Hiển thị danh sách hóa đơn");
            System.out.println("2. Thêm mới hóa đơn");
            System.out.println("3. Tìm kiếm hóa đơn");
            System.out.println("4. Quay lại menu chính");
            System.out.println("===================================");
            System.out.print("Nhập lựa chọn của bạn: ");

            try {
                int choice = Integer.parseInt(sc.nextLine());
                switch (choice) {
                    case 1: showAllInvoices(); break;
                    case 2: addNewInvoice(); break;
                    case 3: displaySearchMenu(); break;
                    case 4: return;
                    default:
                        System.err.println("Lựa chọn không hợp lệ, vui lòng nhập lại!");
                }
            } catch (NumberFormatException e) {
                System.err.println("Định dạng không hợp lệ, vui lòng nhập số!");
            }
        }
    }

    private void showAllInvoices() {
        List<Invoice> list = invoiceService.getInvoices();
        if (list.isEmpty()) {
            System.out.println("Hiện chưa có hóa đơn nào trong hệ thống.");
            return;
        }
        System.out.println("\n--- DANH SÁCH HÓA ĐƠN ---");
        displayInvoiceTable(list);
    }

    private void addNewInvoice() {
        System.out.println("\n--- THỰC HIỆN NHẬP THÔNG TIN HÓA ĐƠN ---");

        int customerId = -1;
        while (true) {
            System.out.print("Nhập ID khách hàng: ");
            try {
                customerId = Integer.parseInt(sc.nextLine());
                Customer c = customerService.getCustomerById(customerId);
                if (c != null) {
                    System.out.println("Khách hàng: " + c.getName());
                    break;
                }
                System.err.println("Không tìm thấy khách hàng ID " + customerId);
            } catch (NumberFormatException e) {
                System.err.println("ID khách hàng phải là một con số nguyên!");
            } catch (Exception e) {
                System.err.println("Lỗi hệ thống: " + e.getMessage());
                return;
            }
        }

        List<InvoiceDetails> detailsList = new ArrayList<>();
        while (true) {
            System.out.print("Nhập ID sản phẩm muốn mua (Nhập 0 để thanh toán): ");
            int pId;
            try {
                pId = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.err.println("ID sản phẩm phải là số nguyên!");
                continue;
            }

            if (pId == 0) break;

            try {
                Product p = productService.getProductById(pId);
                if (p == null) {
                    System.err.println("Sản phẩm không tồn tại!");
                    continue;
                }

                System.out.println("Sản phẩm: " + p.getName() + " | Tồn kho: " + p.getStock() + " | Giá: " + p.getPrice());
                int qty = inputInt("Nhập số lượng mua: ", 1);

                if (qty > p.getStock()) {
                    System.err.println("Số lượng tồn kho không đủ (Hiện còn: " + p.getStock() + ")");
                    continue;
                }

                detailsList.add(new InvoiceDetails(0, 0, pId, qty, p.getPrice()));
                System.out.println("Đã thêm sản phẩm vào hóa đơn.");

            } catch (Exception e) {
                System.err.println("Lỗi hệ thống khi tìm sản phẩm: " + e.getMessage());
            }
        }

        // Lưu hóa đơn
        if (!detailsList.isEmpty()) {
            Invoice invoice = new Invoice(0, customerId, null, BigDecimal.ZERO);
            if (invoiceService.addInvoice(invoice, detailsList)) {
                System.out.println("Thêm hóa đơn mới thành công.");
            } else {
                System.err.println("Thêm hóa đơn thất bại.");
            }
        } else {
            System.out.println("Hủy tạo hóa đơn vì giỏ hàng trống.");
        }
    }

    private void displaySearchMenu() {
        while (true) {
            System.out.println("\n--- MENU TÌM KIẾM HÓA ĐƠN ---");
            System.out.println("1. Tìm theo tên khách hàng");
            System.out.println("2. Tìm theo ngày/tháng/năm");
            System.out.println("3. Quay lại menu hóa đơn");
            System.out.print("Nhập lựa chọn của bạn: ");

            try {
                int choice = Integer.parseInt(sc.nextLine());
                if (choice == 3) break;

                switch (choice) {
                    case 1:
                        System.out.print("Nhập từ khóa tên khách hàng: ");
                        String key = sc.nextLine();
                        displayInvoiceTable(invoiceService.findByName(key));
                        break;
                    case 2:
                        Date date = inputDate("Nhập ngày cần tìm (yyyy-mm-dd): ");
                        displayInvoiceTable(invoiceService.findByDate(date));
                        break;
                    default: System.err.println("Vui lòng chọn từ 1-3.");
                }
            } catch (Exception e) {
                System.err.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    public void displayReportMenu() {
        while (true) {
            System.out.println("\n========= THỐNG KÊ DOANH THU =========");
            System.out.println("1. Doanh thu theo ngày");
            System.out.println("2. Doanh thu theo tháng");
            System.out.println("3. Doanh thu theo năm");
            System.out.println("4. Quay lại menu chính");
            System.out.println("======================================");
            System.out.print("Nhập lựa chọn của bạn: ");

            try {
                int choice = Integer.parseInt(sc.nextLine());
                if (choice == 4) return;

                switch (choice) {
                    case 1:
                        Date day = inputDate("Nhập ngày muốn xem (yyyy-mm-dd): ");
                        System.out.println("Tổng doanh thu ngày " + day + ": " + invoiceService.getRevenueByDay(day) + " VNĐ");
                        break;
                    case 2:
                        int m = inputInt("Nhập tháng (1-12): ", 1);
                        int yM = inputInt("Nhập năm: ", 2000);
                        System.out.println("Tổng doanh thu tháng " + m + "/" + yM + ": " + invoiceService.getRevenueByMonth(m, yM) + " VNĐ");
                        break;
                    case 3:
                        int y = inputInt("Nhập năm: ", 2000);
                        System.out.println("Tổng doanh thu năm " + y + ": " + invoiceService.getRevenueByYear(y) + " VNĐ");
                        break;
                    default: System.err.println("Vui lòng chọn từ 1-4.");
                }
            } catch (Exception e) {
                System.err.println("Nhập liệu không đúng định dạng!");
            }
        }
    }

    private int inputInt(String prompt, int min) {
        while (true) {
            try {
                System.out.print(prompt);
                int val = Integer.parseInt(sc.nextLine());
                if (val >= min) return val;
                System.err.println("Giá trị phải tối thiểu là " + min);
            } catch (Exception e) {
                System.err.println("Vui lòng nhập số nguyên!");
            }
        }
    }

    private Date inputDate(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Date.valueOf(sc.nextLine());
            } catch (Exception e) {
                System.err.println("Định dạng ngày sai (Ví dụ đúng: 2026-04-29)!");
            }
        }
    }

    private void displayInvoiceTable(List<Invoice> list) {
        if (list.isEmpty()) {
            System.out.println("Không tìm thấy dữ liệu hóa đơn phù hợp.");
            return;
        }
        System.out.println("---------------------------------------------------------------------");
        System.out.printf("| %-5s | %-12s | %-15s | %-20s |\n", "Mã HĐ", "Mã Khách", "Ngày tạo", "Tổng tiền (VNĐ)");
        System.out.println("---------------------------------------------------------------------");
        for (Invoice i : list) {
            System.out.printf("| %-5d | %-12d | %-15s | %-20.2f |\n",
                    i.getId(), i.getCustomerId(), i.getCreateAt(), i.getTotalAmount());
        }
        System.out.println("---------------------------------------------------------------------");
    }
}