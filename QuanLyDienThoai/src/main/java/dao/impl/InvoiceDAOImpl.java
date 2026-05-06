package dao.impl;

import dao.interf.IInvoiceDAO;
import model.Invoice;
import model.InvoiceDetails;
import utils.DBUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAOImpl implements IInvoiceDAO {
    @Override
    public List<Invoice> getInvoices() {
        List<Invoice> invoices  = new ArrayList<>();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DBUtil.getConnection();
            String sql = "select * from invoice";
            pstmt = con.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                invoices.add(mapResultSetToInvoice(rs));
            }
        } catch  (Exception e) {
            throw new RuntimeException("Lỗi lấy danh sách hóa đơn", e);
        } finally {
            DBUtil.closeAll(con, pstmt, rs);
        }

        return invoices;
    }

    @Override
    public boolean add(Invoice invoice, List<InvoiceDetails> details) {
        boolean result  = false;
        Connection con = null;
        PreparedStatement psInv = null;
        PreparedStatement psDetail = null;
        PreparedStatement psStock =  null;
        ResultSet  rs = null;

        try {
            con = DBUtil.getConnection();
            con.setAutoCommit(false);

            //Thêm hóa đơn
            String sqlInv = "insert into invoice (customer_id, total_amount) values (?, ?) returning id";
            psInv = con.prepareStatement(sqlInv);
            psInv.setInt(1, invoice.getCustomerId());
            psInv.setBigDecimal(2, invoice.getTotalAmount());
            rs = psInv.executeQuery();

            int invoiceId = 0;
            if (rs.next()) {
                invoiceId = rs.getInt(1);
            }

            //Thêm chi tiết hóa đơn và cập nhật stock
            String sqlDetail = "insert into invoice_details (invoice_id, product_id, quantity, unit_price) values (?, ?, ?, ?)";
            String sqlUpdateStock = "update product set stock = stock - ? where id = ?";
            psDetail = con.prepareStatement(sqlDetail);
            psStock = con.prepareStatement(sqlUpdateStock);

            for (InvoiceDetails item : details) {
                //Thêm chi tiết
                psDetail.setInt(1, invoiceId);
                psDetail.setInt(2, item.getProductId());
                psDetail.setInt(3, item.getQuantity());
                psDetail.setBigDecimal(4, item.getUnitPrice());
                psDetail.executeUpdate();

                //Trừ stock
                psStock.setInt(1, item.getQuantity());
                psStock.setInt(2, item.getProductId());
                psStock.executeUpdate();
            }

            //Nếu không lỗi thì xác nhận lưu
            con.commit();
            result = true;
        } catch (SQLException e) {
            // Nếu có lỗi thì rollback
            try {
                if (con != null) con.rollback();
            } catch (SQLException e1) {
                e1.printStackTrace();
            }
            throw new RuntimeException("Giao dịch thất bại", e);
        } finally {
            DBUtil.closeAll(con, psInv, rs);
            DBUtil.closeAll(con, psDetail, rs);
            DBUtil.closeAll(con, psStock, rs);
        }

        return result;
    }

    @Override
    public List<Invoice> findByName(String customerName) {
        List<Invoice> invoices   = new ArrayList<>();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DBUtil.getConnection();
            String sql = "select * from invoice join customer on customer_id = customer.id where customer.name ilike ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, "%" + customerName + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                invoices.add(mapResultSetToInvoice(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm hóa đơn theo tên khách hàng", e);
        } finally {
            DBUtil.closeAll(con, pstmt, rs);
        }

        return invoices;
    }

    @Override
    public List<Invoice> findByDate(Date date) {
        List<Invoice> invoices =  new ArrayList<>();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DBUtil.getConnection();
            String sql = "select * from invoice where date(create_at) = ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setDate(1, date);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                invoices.add(mapResultSetToInvoice(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm hóa đơn theo ngày", e);
        } finally {
            DBUtil.closeAll(con, pstmt, rs);
        }

        return invoices;
    }

    @Override
    public BigDecimal getRevenueByDay(Date date) {
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        BigDecimal total =  new BigDecimal(0);

        try {
            con = DBUtil.getConnection();
            String sql = "select sum(total_amount) from invoice where date(create_at) = ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setDate(1, date);
            rs = pstmt.executeQuery();

            if (rs.next() && rs.getBigDecimal(1) != null) {
                total = rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thống kê theo ngày", e);
        }  finally {
            DBUtil.closeAll(con, pstmt, rs);
        }

        return total;
    }

    @Override
    public BigDecimal getRevenueByMonth(int month, int year) {
        BigDecimal  total = new BigDecimal(0);
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DBUtil.getConnection();
            String sql = "select sum(total_amount) from invoice where extract(month from create_at) = ? and extract(year from create_at) = ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, month);
            pstmt.setInt(2, year);
            rs = pstmt.executeQuery();

            if (rs.next() && rs.getBigDecimal(1) != null) {
                total = rs.getBigDecimal(1);
            }
        } catch  (SQLException e) {
            throw new RuntimeException("Lỗi thống kê tháng", e);
        }  finally {
            DBUtil.closeAll(con, pstmt, rs);
        }

        return total;
    }

    @Override
    public BigDecimal getRevenueByYear(int year) {
        BigDecimal total = new BigDecimal(0);
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DBUtil.getConnection();
            String sql = "select sum(total_amount) from invoice where extract(year from create_at) = ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, year);
            rs = pstmt.executeQuery();

            if(rs.next() && rs.getBigDecimal(1) != null) {
                total = rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thống kê năm", e);
        } finally {
            DBUtil.closeAll(con, pstmt, rs);
        }

        return total;
    }

    private Invoice mapResultSetToInvoice(ResultSet rs) throws SQLException {
        Invoice  i = new Invoice();
        i.setId(rs.getInt("id"));
        i.setCustomerId(rs.getInt("customer_id"));
        i.setCreateAt(rs.getTimestamp("create_at"));
        i.setTotalAmount(rs.getBigDecimal("total_amount"));
        return i;
    }
}
