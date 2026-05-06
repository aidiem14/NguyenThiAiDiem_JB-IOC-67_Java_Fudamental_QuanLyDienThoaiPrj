package dao.interf;

import model.Product;

import java.math.BigDecimal;
import java.util.List;

public interface IProductDAO {
    //Hiển thị danh sách sản phẩm
    List<Product> getProducts();

    //Lấy sản phẩm theo ID
    Product getProductById(int productId);

    //Thêm mới sản phẩm
    boolean addProduct(Product product);

    //Cập nhật thông tin sản phẩm
    boolean updateProduct(Product product);

    //Xóa sản phẩm
    boolean deleteProduct(int productId);

    //Tìm kiếm sản phẩm theo nhãn hàng
    List<Product> findByBrand(String brand);

    //Tìm kiếm sản phẩm theo khoảng giá
    List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

    //Tìm kiếm sản phẩm theo tồn kho
    List<Product> findByStock(int maxStock);
}