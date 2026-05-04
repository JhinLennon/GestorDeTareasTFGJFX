package org.gestordetareas.controllers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ForgotPasswordController {

    public void open(Stage owner) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/forgot_password.fxml")
        );
        Parent root = loader.load();
        Stage dialog = new Stage();
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initOwner(owner);
        dialog.setTitle("Recuperar contraseña");
        dialog.setScene(new Scene(root));
        dialog.setResizable(false);
        dialog.show();
    }
}