package business.impl;

import business.interf.IProductService;
import dao.impl.ProductDAOImpl;
import dao.interf.IProductDAO;
import model.Product;

import java.math.BigDecimal;
import java.util.List;

public class ProductServiceImpl implements IProductService {
    private IProductDAO productDAO =  new ProductDAOImpl();

    @Override
    public List<Product> getProducts() {
        return productDAO.getProducts();
    }

    @Override
    public Product getProductById(int productId) {
        return productDAO.getProductById(productId);
    }

    @Override
    public boolean addProduct(Product product) {
        if (product.getPrice().compareTo(BigDecimal.ZERO) < 0) return false;
        if (product.getStock() < 0) return false;
        return productDAO.addProduct(product);
    }

    @Override
    public boolean updateProduct(Product product) {
        return productDAO.updateProduct(product);
    }

    @Override
    public boolean deleteProduct(int productId) {
        return productDAO.deleteProduct(productId);
    }

    @Override
    public List<Product> findByBrand(String brand) {
        return productDAO.findByBrand(brand);
    }

    @Override
    public List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return productDAO.findByPriceRange(minPrice, maxPrice);
    }

    @Override
    public List<Product> findByStock(int maxStock) {
        return productDAO.findByStock(maxStock);
    }
}
