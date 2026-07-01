package com.chat.client.ui;

import com.chat.util.DBUtil;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginUI {

    public void show(Stage stage) {

        TextField user = new TextField();
        user.setPromptText("Username");

        PasswordField pass = new PasswordField();
        pass.setPromptText("Password");

        Button login = new Button("Login");
        Button goRegister = new Button("Register");

        login.setOnAction(e -> {
            try {
                Connection con = DBUtil.getConnection();

                String sql = "SELECT * FROM users WHERE username=? AND password=?";
                PreparedStatement ps = con.prepareStatement(sql);

                ps.setString(1, user.getText());
                ps.setString(2, pass.getText());

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    new ChatUI(user.getText()).show(stage);
                } else {
                    Alert a = new Alert(Alert.AlertType.ERROR);
                    a.setContentText("Invalid Login!");
                    a.show();
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        goRegister.setOnAction(e -> new RegisterUI().show(stage));

        VBox root = new VBox(10, user, pass, login, goRegister);

        stage.setScene(new Scene(root, 300, 250));
        stage.setTitle("Login");
        stage.show();
    }
}