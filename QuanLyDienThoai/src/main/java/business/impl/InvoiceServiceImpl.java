package business.impl;

import business.interf.IInvoiceService;
import dao.impl.InvoiceDAOImpl;
import dao.interf.IInvoiceDAO;
import model.Invoice;
import model.InvoiceDetails;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

public class InvoiceServiceImpl implements IInvoiceService {
    private IInvoiceDAO invoiceDAO = new InvoiceDAOImpl();

    @Override
    public List<Invoice> getInvoices() {
        return invoiceDAO.getInvoices();
    }

    @Override
    public boolean addInvoice(Invoice invoice, List<InvoiceDetails> details) {
        if (details == null || details.isEmpty()) return false;

        BigDecimal total = BigDecimal.ZERO;
        for (InvoiceDetails item : details) {
            BigDecimal itemTotal = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
            total = total.add(itemTotal);
        }
        invoice.setTotalAmount(total);

        return invoiceDAO.add(invoice, details);
    }

    @Override
    public List<Invoice> findByName(String customerName) {
        return invoiceDAO.findByName(customerName);
    }

    @Override
    public List<Invoice> findByDate(Date date) {
        return invoiceDAO.findByDate(date);
    }

    @Override
    public BigDecimal getRevenueByDay(Date date) {
        return invoiceDAO.getRevenueByDay(date);
    }

    @Override
    public BigDecimal getRevenueByMonth(int month, int year) {
        return invoiceDAO.getRevenueByMonth(month, year);
    }

    @Override
    public BigDecimal getRevenueByYear(int year) {
        return invoiceDAO.getRevenueByYear(year);
    }
}