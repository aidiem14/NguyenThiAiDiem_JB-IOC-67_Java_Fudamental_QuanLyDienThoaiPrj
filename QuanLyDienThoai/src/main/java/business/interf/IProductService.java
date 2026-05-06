package business.interf;

import model.Product;

import java.math.BigDecimal;
import java.util.List;

public interface IProductService {
    List<Product> getProducts();
    Product getProductById(int productId);
    boolean addProduct(Product product);
    boolean updateProduct(Product product);
    boolean deleteProduct(int productId);
    List<Product> findByBrand(String brand);
    List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);
    List<Product> findByStock(int maxStock);
}
