package com.chat.dao;

import com.chat.model.User;
import com.chat.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class UserDao {

    public boolean registerUser(User user) {

        try {

            Connection con =
                    DBUtil.getConnection();

            String sql =
                    "insert into users(username,password) values(?,?)";
            //            should match table name and column names

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1,
                    user.getUsername());

            ps.setString(2,
                    user.getPassword());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}