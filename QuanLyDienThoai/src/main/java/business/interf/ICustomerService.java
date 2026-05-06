package business.interf;

import model.Customer;

import java.util.List;

public interface ICustomerService {
    List<Customer> getCustomers();
    boolean  addCustomer(Customer customer);
    boolean updateCustomer(Customer customer);
    boolean deleteCustomer(int customerId);
    Customer getCustomerById (int customerId);
}
