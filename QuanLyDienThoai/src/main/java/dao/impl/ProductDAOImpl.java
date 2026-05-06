package dao.impl;

import dao.interf.IProductDAO;
import model.Product;
import utils.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDAOImpl implements IProductDAO {
    @Override
    public List<Product> getProducts() {
        List<Product>  products = new ArrayList<>();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DBUtil.getConnection();
            String sql = "select * from product order by id desc";
            pstmt = con.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách sản phẩm", e);
        } finally {
            DBUtil.closeAll(con, pstmt, rs);
        }

        return products;
    }

    @Override
    public Product getProductById(int productId) {
        Connection con  = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DBUtil.getConnection();
            String sql = "select * from product where id = ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, productId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToProduct(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy ID sản phẩm", e);
        } finally {
            DBUtil.closeAll(con, pstmt, rs);
        }

        return null;
    }

    @Override
    public boolean addProduct(Product product) {
        boolean result = false;
        Connection  con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DBUtil.getConnection();
            String sql = "insert into product (name, brand, price, stock) values (?, ?, ?, ?)";
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getBrand());
            pstmt.setBigDecimal(3, product.getPrice());
            pstmt.setInt(4, product.getStock());

            if (pstmt.executeUpdate() > 0) {
                result = true;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm sản phẩm", e);
        } finally {
            DBUtil.closeAll(con, pstmt, null);
        }

        return result;
    }

    @Override
    public boolean updateProduct(Product product) {
        boolean result  = false;
        Connection  con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con =  DBUtil.getConnection();
            String sql = "update product set name = ?, brand = ?, price = ?, stock = ? where id = ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getBrand());
            pstmt.setBigDecimal(3, product.getPrice());
            pstmt.setInt(4, product.getStock());
            pstmt.setInt(5, product.getId());

            if (pstmt.executeUpdate() > 0) {
                result  = true;
            }
        } catch  (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật sản phẩm", e);
        } finally {
            DBUtil.closeAll(con, pstmt, null);
        }

        return result;
    }

    @Override
    public boolean deleteProduct(int productId) {
        boolean result = false;
        Connection  con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DBUtil.getConnection();
            String sql = "delete from product where id = ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, productId);

            if (pstmt.executeUpdate() > 0) {
                result = true;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa sản phẩm", e);
        }  finally {
            DBUtil.closeAll(con, pstmt, null);
        }

        return result;
    }

    @Override
    public List<Product> findByBrand(String brand) {
        List<Product> products = new ArrayList<>();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DBUtil.getConnection();
            String sql = "select * from product where brand ilike ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, "%" + brand + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm kiếm theo tên brand", e);
        }  finally {
            DBUtil.closeAll(con, pstmt, rs);
        }

        return products;
    }

    @Override
    public List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        List<Product> products =  new ArrayList<>();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DBUtil.getConnection();
            String sql = "select * from product where price between ? and ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setBigDecimal(1, minPrice);
            pstmt.setBigDecimal(2, maxPrice);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch  (SQLException e) {
            throw new RuntimeException("Lỗi tìm kiếm theo khoảng giá", e);
        } finally {
            DBUtil.closeAll(con, pstmt, rs);
        }

        return products;
    }

    @Override
    public List<Product> findByStock(int maxStock) {
        List<Product>  products = new ArrayList<>();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DBUtil.getConnection();
            String sql = "select * from product where stock <= ? order by stock asc";
            pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, maxStock);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch  (SQLException e) {
            throw new RuntimeException("Lỗi tìm kiếm theo hàng tồn kho", e);
        } finally {
            DBUtil.closeAll(con, pstmt, rs);
        }

        return products;
    }

    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setBrand(rs.getString("brand"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setStock(rs.getInt("stock"));
        return p;
    }
}
