package presentation;

import business.impl.CustomerServiceImpl;
import business.interf.ICustomerService;
import model.Customer;

import java.util.List;
import java.util.Scanner;

public class CustomerView {
    private final ICustomerService customerService = new CustomerServiceImpl();
    private final Scanner sc = new Scanner(System.in);

    public void displayMenu() {
        while (true) {
            System.out.println("\n========= QUẢN LÝ KHÁCH HÀNG =========");
            System.out.println("1. Hiển thị danh sách khách hàng");
            System.out.println("2. Thêm khách hàng mới");
            System.out.println("3. Cập nhật thông tin khách hàng");
            System.out.println("4. Xóa khách hàng theo ID");
            System.out.println("5. Quay lại menu chính");
            System.out.println("======================================");
            System.out.print("Nhập lựa chọn của bạn: ");

            try {
                int choice = Integer.parseInt(sc.nextLine());
                switch (choice) {
                    case 1: showAllCustomers(); break;
                    case 2: addNewCustomer(); break;
                    case 3: updateCustomer(); break;
                    case 4: deleteCustomer(); break;
                    case 5: return;
                    default:
                        System.err.println("Lỗi: Lựa chọn không hợp lệ, vui lòng chọn từ 1 đến 5.");
                }
            } catch (NumberFormatException e) {
                System.err.println("Lỗi: Định dạng không hợp lệ, vui lòng nhập một số nguyên.");
            }
        }
    }

    private void showAllCustomers() {
        List<Customer> list = customerService.getCustomers();
        System.out.println("\n--- DANH SÁCH KHÁCH HÀNG HIỆN CÓ ---");
        displayTable(list);
    }

    private void addNewCustomer() {
        System.out.println("\n--- NHẬP THÔNG TIN KHÁCH HÀNG MỚI ---");
        String name = inputNonEmptyString("Nhập tên khách hàng: ");
        String phone = inputPhone();
        String email = inputEmail();
        System.out.print("Nhập địa chỉ (nhấn Enter để bỏ qua): ");
        String address = sc.nextLine().trim();

        Customer c = new Customer(0, name, phone, email, address);
        if (customerService.addCustomer(c)) {
            System.out.println("Thêm khách hàng mới thành công.");
        } else {
            System.err.println("Thêm khách hàng thất bại.");
        }
    }

    private void updateCustomer() {
        while (true) {
            System.out.print("Nhập ID khách hàng cần cập nhật: ");
            try {
                int id = Integer.parseInt(sc.nextLine());
                Customer current = customerService.getCustomerById(id);

                if (current == null) {
                    System.err.println("Không tìm thấy khách hàng với ID " + id + ". Vui lòng nhập lại.");
                    continue;
                }

                System.out.println("Thông tin hiện tại của khách hàng: " + current.getName());
                System.out.println("(Nhấn Enter nếu bạn không muốn thay đổi thông tin)");

                String name = inputWithDefault("Nhập tên mới", current.getName());
                String phone = inputWithDefault("Nhập số điện thoại mới", current.getPhone());
                String email = inputWithDefault("Nhập email mới", current.getEmail());
                String address = inputWithDefault("Nhập địa chỉ mới", current.getAddress());

                if (customerService.updateCustomer(new Customer(id, name, phone, email, address))) {
                    System.out.println("Thông báo: Cập nhật thông tin thành công.");
                }
                break;
            } catch (NumberFormatException e) {
                System.err.println("ID khách hàng phải là số nguyên.");
            }
        }
    }

    private void deleteCustomer() {
        while (true) {
            System.out.print("Nhập ID khách hàng muốn xóa: ");
            try {
                int id = Integer.parseInt(sc.nextLine());
                Customer c = customerService.getCustomerById(id);

                if (c == null) {
                    System.err.println("Lỗi: ID khách hàng không tồn tại trên hệ thống.");
                    continue;
                }

                System.out.print("Bạn có chắc chắn muốn xóa khách hàng '" + c.getName() + "' không? (Y/N): ");
                if (sc.nextLine().equalsIgnoreCase("Y")) {
                    if (customerService.deleteCustomer(id)) {
                        System.out.println("Đã xóa khách hàng.");
                    } else {
                        System.err.println("Không thể xóa khách hàng.");
                    }
                } else {
                    System.out.println("Thao tác xóa đã được hủy bỏ.");
                }
                break;
            } catch (NumberFormatException e) {
                System.err.println("Vui lòng nhập số nguyên cho mã khách hàng.");
            }
        }
    }

    private String inputNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String val = sc.nextLine().trim();
            if (!val.isEmpty()) {
                return val;
            }
            System.err.println("Thông tin này không được phép để trống.");
        }
    }

    private String inputPhone() {
        while (true) {
            System.out.print("Nhập số điện thoại (đúng 10 chữ số): ");
            String phone = sc.nextLine().trim();
            if (phone.matches("\\d{10}")) {
                return phone;
            }
            System.err.println("Số điện thoại không hợp lệ. Vui lòng nhập đúng 10 chữ số.");
        }
    }

    private String inputEmail() {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        while (true) {
            System.out.print("Nhập email: ");
            String email = sc.nextLine().trim();
            if (email.isEmpty() || email.matches(emailRegex)) {
                return email;
            }
            System.err.println("Email không đúng định dạng (Ví dụ: abc@gmail.com).");
        }
    }

    private String inputWithDefault(String prompt, String oldVal) {
        System.out.print(prompt + " [" + oldVal + "]: ");
        String in = sc.nextLine().trim();
        return in.isEmpty() ? oldVal : in;
    }

    private void displayTable(List<Customer> list) {
        if (list.isEmpty()) {
            System.out.println("Thông báo: Hiện tại chưa có khách hàng nào trong danh sách.");
            return;
        }
        System.out.println("-------------------------------------------------------------------------");
        System.out.printf("| %-4s | %-20s | %-12s | %-25s |\n", "ID", "Họ và tên", "Điện thoại", "Email");
        System.out.println("-------------------------------------------------------------------------");
        for (Customer c : list) {
            System.out.printf("| %-4d | %-20s | %-12s | %-25s |\n",
                    c.getId(), c.getName(), c.getPhone(), c.getEmail());
        }
        System.out.println("-------------------------------------------------------------------------");
    }
}