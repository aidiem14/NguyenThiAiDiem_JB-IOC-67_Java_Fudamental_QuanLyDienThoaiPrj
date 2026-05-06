package dao.impl;

import dao.interf.ICustomerDAO;
import model.Customer;
import utils.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAOImpl implements ICustomerDAO {
    @Override
    public List<Customer> getCustomers() {
        List<Customer> customers =  new ArrayList<>();

        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            //Mở kết nối
            con = DBUtil.getConnection();

            String sql = "select * from customer order by id DESC";
            pstmt = con.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách khách hàng", e);
        } finally {
            DBUtil.closeAll(con, pstmt, rs);
        }
        return customers;
    }

    @Override
    public boolean addCustomer(Customer customer) {
        boolean result =  false;
        Connection con = null;
        PreparedStatement pstmt = null;

        try {
            con = DBUtil.getConnection();
            String sql = "insert into customer (name, phone, email, address) values (?, ?, ?, ?)";
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getPhone());
            if (customer.getEmail() == null || customer.getEmail().trim().isEmpty()) {
                pstmt.setNull(3, java.sql.Types.VARCHAR);
            } else {
                pstmt.setString(3, customer.getEmail());
            }
            if (customer.getAddress() == null || customer.getAddress().trim().isEmpty()) {
                pstmt.setNull(4, java.sql.Types.VARCHAR);
            } else {
                pstmt.setString(4, customer.getAddress());
            }

            if (pstmt.executeUpdate() > 0) {
                result = true;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm khách hàng", e);
        } finally {
            DBUtil.closeAll(con, pstmt, null);
        }

        return result;
    }

    @Override
    public boolean updateCustomer(Customer customer) {
        boolean result  = false;
        Connection con = null;
        PreparedStatement pstmt = null;

        try {
            con = DBUtil.getConnection();
            String sql = "update customer set name=?, phone=?, email=?, address=? where id=?";
            pstmt = con.prepareStatement(sql);

            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getPhone());
            pstmt.setString(3, customer.getEmail());
            pstmt.setString(4, customer.getAddress());
            pstmt.setInt(5, customer.getId());

            if(pstmt.executeUpdate() > 0) {
                result = true;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật khách hàng", e);
        } finally {
            DBUtil.closeAll(con, pstmt, null);
        }

        return result;
    }

    @Override
    public boolean deleteCustomer(int customerId) {
        boolean  result = false;
        Connection con = null;
        PreparedStatement pstmt = null;

        try {
            con = DBUtil.getConnection();

            String sql = "delete from customer where id=?";
            pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, customerId);

            if (pstmt.executeUpdate() > 0) {
                result = true;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa khách hàng", e);
        } finally {
            DBUtil.closeAll(con, pstmt, null);
        }

        return  result;
    }

    @Override
    public Customer getCustomerById(int customerId) {
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DBUtil.getConnection();

            String sql = "select * from customer where id = ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, customerId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToCustomer(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm khách hàng theo ID", e);
        } finally {
            DBUtil.closeAll(con, pstmt, rs);
        }
        return null;
    }

    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setPhone(rs.getString("phone"));
        c.setEmail(rs.getString("email"));
        c.setAddress(rs.getString("address"));
        return c;
    }
}
