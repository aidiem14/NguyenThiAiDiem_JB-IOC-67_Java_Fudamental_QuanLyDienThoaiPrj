package business.interf;

import model.Invoice;
import model.InvoiceDetails;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

public interface IInvoiceService {
    List<Invoice> getInvoices();
    boolean addInvoice(Invoice invoice, List<InvoiceDetails> details);
    List<Invoice> findByName(String customerName);
    List<Invoice> findByDate (Date date);
    BigDecimal getRevenueByDay (Date date);
    BigDecimal getRevenueByMonth (int month, int year);
    BigDecimal getRevenueByYear (int year);
}
