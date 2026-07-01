package com.chat.dao;

import com.chat.model.Message;
import com.chat.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class MessageDao {

    public void saveMessage(Message msg) {

        try {

            Connection con =
                    DBUtil.getConnection();

            String sql =
                    "insert into messages(sender,message) values(?,?)";
               //    should match table name and column names

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1,
                    msg.getSender());

            ps.setString(2,
                    msg.getMessage());

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}