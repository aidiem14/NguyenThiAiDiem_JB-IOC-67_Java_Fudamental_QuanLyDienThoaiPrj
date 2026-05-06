package presentation;

import business.impl.ProductServiceImpl;
import business.interf.IProductService;
import model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class ProductView {
    private final IProductService productService =  new ProductServiceImpl();
    private final Scanner sc = new Scanner(System.in);

    public void displayMenu() {
        while (true) {
            System.out.println("\n========= QUẢN LÝ SẢN PHẨM =========");
            System.out.println("1. Hiển thị danh sách sản phẩm");
            System.out.println("2. Thêm sản phẩm mới");
            System.out.println("3. Cập nhật thông tin sản phẩm");
            System.out.println("4. Xóa sản phẩm theo ID");
            System.out.println("5. Tìm kiếm theo Brand");
            System.out.println("6. Tìm kiếm theo khoảng giá");
            System.out.println("7. Tìm kiếm theo tồn kho");
            System.out.println("8. Quay lại menu chính");
            System.out.println("====================================");
            System.out.print("Nhập lựa chọn: ");

            try {
                int choice = Integer.parseInt(sc.nextLine());
                switch (choice) {
                    case 1: showAllProducts(); break;
                    case 2: addNewProduct(); break;
                    case 3: updateProduct(); break;
                    case 4: deleteProduct(); break;
                    case 5: searchByBrand(); break;
                    case 6: searchByPriceRange(); break;
                    case 7: searchByStock(); break;
                    case 8: return;
                    default: System.err.println("Lựa chọn không hợp lệ, vui lòng nhập lại!");
                }
            } catch (NumberFormatException e) {
                System.err.println("Lỗi: Vui lòng nhập một con số!");
            }
        }
    }

    private void showAllProducts() {
        List<Product> list = productService.getProducts();
        displayTable(list);
    }

    private void addNewProduct() {
        System.out.println("\n--- THỰC HIỆN NHẬP THÔNG TIN SẢN PHẨM ---");
        String name = inputNonEmptyString("Nhập tên sản phẩm: ");
        String brand = inputNonEmptyString("Nhập hãng sản xuất: ");
        BigDecimal price = inputBigDecimal("Nhập giá bán: ");
        int stock = inputInt("Nhập số lượng tồn kho: ", 0);

        Product p = new Product(0, name, brand, price, stock);
        if (productService.addProduct(p)) {
            System.out.println("Thêm sản phẩm mới thành công!");
        }
    }

    private void updateProduct() {
        while (true) {
            System.out.print("Nhập ID sản phẩm cần cập nhật: ");
            String inputId = sc.nextLine();
            try {
                int id = Integer.parseInt(inputId);
                Product current = productService.getProductById(id);

                if (current == null) {
                    System.err.println("Không có ID phù hợp! Vui lòng nhập lại!");
                    continue;
                }

                System.out.println("Đã tìm thấy: " + current.getName() + " | Giá: " + current.getPrice());
                System.out.println("(Nhấn Enter nếu bạn không muốn thay đổi thông tin)");

                String name = inputWithDefault("Nhập tên mới", current.getName());
                String brand = inputWithDefault("Nhập hãng mới", current.getBrand());
                BigDecimal price = inputBigDecimalWithDefault("Nhập giá mới", current.getPrice());
                int stock = inputIntWithDefault("Nhập tồn kho mới", current.getStock());

                if (productService.updateProduct(new Product(id, name, brand, price, stock))) {
                    System.out.println("Cập nhật thành công!");
                }
                break;
            } catch (NumberFormatException e) {
                System.err.println("ID phải là một số nguyên!");
            }
        }
    }

    private void deleteProduct() {
        while (true) {
            System.out.print("Nhập ID sản phẩm muốn xóa: ");
            try {
                int id = Integer.parseInt(sc.nextLine());
                Product p = productService.getProductById(id);

                if (p == null) {
                    System.err.println("ID sản phẩm không tồn tại, vui lòng nhập lại!");
                    continue;
                }

                System.out.print("Bạn có chắc muốn xóa '" + p.getName() + "'? (Y/N): ");
                if (sc.nextLine().equalsIgnoreCase("Y")) {
                    if (productService.deleteProduct(id)) {
                        System.out.println("Xóa thành công!");
                    } else {
                        System.err.println("Không thể xóa vì sản phẩm này đã có trong lịch sử hóa đơn!");
                    }
                }
                break;
            } catch (NumberFormatException e) {
                System.err.println("ID phải là số!");
            }
        }
    }

    private void searchByBrand() {
        System.out.print("Nhập tên hãng cần tìm: ");
        String brand = sc.nextLine();
        displayTable(productService.findByBrand(brand));
    }

    private void searchByPriceRange() {
        System.out.println("--- Nhập khoảng giá để tìm kiếm ---");
        BigDecimal min = inputBigDecimal("Giá thấp nhất: ");
        BigDecimal max = inputBigDecimal("Giá cao nhất: ");
        displayTable(productService.findByPriceRange(min, max));
    }

    private void searchByStock() {
        System.out.print("Nhập ngưỡng tồn kho muốn tìm: ");
        int threshold = inputInt("", 0);
        displayTable(productService.findByStock(threshold));
    }


    private String inputNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String val = sc.nextLine().trim();
            if (!val.isEmpty()) return val;
            System.err.println("Không được để trống!");
        }
    }

    private int inputInt(String prompt, int min) {
        while (true) {
            try {
                if (!prompt.isEmpty()) System.out.print(prompt);
                int val = Integer.parseInt(sc.nextLine());
                if (val >= min) return val;
                System.err.println("Phải nhập số >= " + min);
            } catch (Exception e) {
                System.err.println("Vui lòng nhập một số nguyên!");
            }
        }
    }

    private BigDecimal inputBigDecimal(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                BigDecimal val = new BigDecimal(sc.nextLine());
                if (val.compareTo(BigDecimal.ZERO) >= 0) return val;
                System.err.println("Giá không được âm!");
            } catch (Exception e) {
                System.err.println("Vui lòng nhập số tiền hợp lệ!");
            }
        }
    }

    private String inputWithDefault(String prompt, String oldVal) {
        System.out.print(prompt + " [" + oldVal + "]: ");
        String in = sc.nextLine().trim();
        return in.isEmpty() ? oldVal : in;
    }

    private int inputIntWithDefault(String prompt, int oldVal) {
        System.out.print(prompt + " [" + oldVal + "]: ");
        String in = sc.nextLine().trim();
        if (in.isEmpty()) return oldVal;
        try { return Integer.parseInt(in); } catch (Exception e) { return oldVal; }
    }

    private BigDecimal inputBigDecimalWithDefault(String prompt, BigDecimal oldVal) {
        System.out.print(prompt + " [" + oldVal + "]: ");
        String in = sc.nextLine().trim();
        if (in.isEmpty()) return oldVal;
        try { return new BigDecimal(in); } catch (Exception e) { return oldVal; }
    }

    private void displayTable(List<Product> list) {
        if (list.isEmpty()) {
            System.out.println("Không tìm thấy kết quả phù hợp!");
            return;
        }
        System.out.println("\n-------------------------------------------------------------------------");
        System.out.printf("| %-4s | %-20s | %-12s | %-12s | %-6s |\n", "ID", "Tên sản phẩm", "Hãng", "Giá", "Kho");
        System.out.println("-------------------------------------------------------------------------");
        for (Product p : list) {
            System.out.printf("| %-4d | %-20s | %-12s | %-12.0f | %-6d |\n",
                    p.getId(), p.getName(), p.getBrand(), p.getPrice(), p.getStock());
        }
        System.out.println("-------------------------------------------------------------------------");
    }
}
