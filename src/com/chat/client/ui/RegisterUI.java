package com.chat.client.ui;

import com.chat.util.DBUtil;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class RegisterUI {

    public void show(Stage stage) {

        TextField user = new TextField();
        user.setPromptText("Username");

        PasswordField pass = new PasswordField();
        pass.setPromptText("Password");

        Button register = new Button("Register");

        register.setOnAction(e -> {
            try {
                Connection con = DBUtil.getConnection();

                String sql = "INSERT INTO users(username, password) VALUES (?,?)";
                PreparedStatement ps = con.prepareStatement(sql);

                ps.setString(1, user.getText());
                ps.setString(2, pass.getText());

                ps.executeUpdate();

                Alert a = new Alert(Alert.AlertType.INFORMATION);
                a.setContentText("Registered Successfully!");
                a.show();

                new LoginUI().show(stage);

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        VBox root = new VBox(10, user, pass, register);

        stage.setScene(new Scene(root, 300, 200));
        stage.setTitle("Register");
        stage.show();
    }
}