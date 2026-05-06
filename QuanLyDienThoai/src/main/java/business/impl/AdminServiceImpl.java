package business.impl;

import business.interf.IAdminService;
import dao.impl.AdminDAOImpl;
import dao.interf.IAdminDAO;
import model.Admin;

public class AdminServiceImpl implements IAdminService {
    private IAdminDAO adminDAO =  new AdminDAOImpl();

    @Override
    public Admin login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return null;
        }

        Admin admin = adminDAO.login(username, password);

        return admin;
    }
}
