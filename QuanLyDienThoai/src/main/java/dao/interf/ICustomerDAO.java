package dao.interf;

import model.Customer;
import java.util.List;

public interface ICustomerDAO {
    //Hiển thị danh sách khách hàng
    List<Customer> getCustomers();

    //Thêm mới khách hàng
    boolean  addCustomer(Customer customer);

    //Cập nhật thông tin khách hàng
    boolean updateCustomer(Customer customer);

    //Xóa khách hàng
    boolean deleteCustomer(int customerId);

    //Lấy thông tin khách hàng bằng ID
    Customer getCustomerById (int customerId);
}
