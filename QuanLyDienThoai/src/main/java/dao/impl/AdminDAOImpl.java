package dao.impl;

import dao.interf.IAdminDAO;
import model.Admin;
import utils.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminDAOImpl implements IAdminDAO {
    @Override
    public Admin login(String username, String password) {
        Connection con = null;
        PreparedStatement pstmt  = null;
        ResultSet rs  = null;
        Admin admin = null;

        try {
            //Mở kết nối
            con = DBUtil.getConnection();

            //Select
            String sql = "select * from admin where username=? and password=?";
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);

            rs = pstmt.executeQuery();

            if (rs.next()) {
                admin = new Admin();
                admin.setId(rs.getInt("id"));
                admin.setUsername(rs.getString("username"));
                admin.setPassword(rs.getString("password"));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn Admin", e);
        } finally {
            DBUtil.closeAll(con, pstmt, rs);
        }

        return admin;
    }
}
