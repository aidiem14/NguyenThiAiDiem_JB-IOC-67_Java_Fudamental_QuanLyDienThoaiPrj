package business.impl;

import business.interf.ICustomerService;
import dao.impl.CustomerDAOImpl;
import dao.interf.ICustomerDAO;
import model.Customer;

import java.util.List;

public class CustomerServiceImpl implements ICustomerService {
    private ICustomerDAO customerDAO = new CustomerDAOImpl();

    @Override
    public List<Customer> getCustomers() {
        return customerDAO.getCustomers();
    }

    @Override
    public boolean addCustomer(Customer customer) {
        if (customer.getName() == null || customer.getName().trim().isEmpty()) return false;
        if (customer.getPhone() == null || customer.getPhone().trim().isEmpty()) return false;
        return customerDAO.addCustomer(customer);
    }

    @Override
    public boolean updateCustomer(Customer customer) {
        if (getCustomerById(customer.getId()) == null) return false;
        return customerDAO.updateCustomer(customer);
    }

    @Override
    public boolean deleteCustomer(int customerId) {
        return customerDAO.deleteCustomer(customerId);
    }

    @Override
    public Customer getCustomerById(int customerId) {
        return customerDAO.getCustomerById(customerId);
    }
}