package dao.interf;

import model.Invoice;
import model.InvoiceDetails;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

public interface IInvoiceDAO {
    //Hiển thị danh sách hóa đơn
    List<Invoice> getInvoices();

    //Thêm mới hóa đơn
    boolean add(Invoice invoice, List<InvoiceDetails> details);

    //Tìm kiếm theo tên khách
    List<Invoice> findByName(String customerName);

    //Tìm kiếm theo ngày
    List<Invoice> findByDate (Date date);

    //Thống kê doanh thu theo ngày
    BigDecimal getRevenueByDay (Date date);

    //Thống kê doanh thu theo tháng
    BigDecimal getRevenueByMonth (int month, int year);

    //Thống kê doanh thu theo năm
    BigDecimal getRevenueByYear (int year);
}
