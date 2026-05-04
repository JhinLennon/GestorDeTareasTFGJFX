package org.gestordetareas.controllers;

import core.api.ApiClient;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.gestordetareas.Main;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterController {

    private static final double MIN_DIVIDER = 0.25;
    private static final double MAX_DIVIDER = 0.50;

    private Stage stage;
    private Main  main;

    @FXML private SplitPane     rootPane;
    @FXML private Button        zoomInBtn, zoomOutBtn, registerBtn,
            togglePasswordBtn, toggleConfirmBtn;
    @FXML private VBox          contentBox, nameBlock, emailBlock,
            passBlock, confirmBlock, linksBox;
    @FXML private Label         titleLabel, nameLabel, emailLabel,
            passLabel, confirmLabel, loginLink, footerLabel;
    @FXML private TextField     nameField, emailField, passTextField, confirmTextField;
    @FXML private PasswordField passField, confirmField;

    public void init(Stage stage, Main main) {
        this.stage = stage;
        this.main  = main;
    }

    @FXML
    public void initialize() {
        setupZoom();

        togglePasswordBtn.setOnAction(e -> toggleField(passField, passTextField, togglePasswordBtn));
        toggleConfirmBtn.setOnAction(e -> toggleField(confirmField, confirmTextField, toggleConfirmBtn));
        registerBtn.setOnAction(e -> doRegister());

        loginLink.setCursor(Cursor.HAND);
        loginLink.setOnMouseClicked(e -> {
            try { main.loadLogin(); } catch (Exception ex) { ex.printStackTrace(); }
        });

        Platform.runLater(() -> {
            enableFields();
            rootPane.setDividerPositions(MAX_DIVIDER);
            applyZoom(MAX_DIVIDER);
        });
    }

    private void toggleField(PasswordField pf, TextField tf, Button btn) {
        if (pf.isVisible()) {
            tf.setText(pf.getText());
            pf.setVisible(false);  pf.setManaged(false);
            tf.setVisible(true);   tf.setManaged(true);
            btn.setText("🙈");
        } else {
            pf.setText(tf.getText());
            tf.setVisible(false);  tf.setManaged(false);
            pf.setVisible(true);   pf.setManaged(true);
            btn.setText("👁");
        }
    }

    private void doRegister() {
        String password = passField.isVisible() ? passField.getText() : passTextField.getText();
        String confirm  = confirmField.isVisible() ? confirmField.getText() : confirmTextField.getText();
        String nombre   = nameField.getText().trim();
        String email    = emailField.getText().trim();

        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) return;

        if (!password.equals(confirm)) {
            confirmField.setStyle(confirmField.getStyle() +
                    "-fx-border-color: #EF4444; -fx-border-radius: 10;");
            confirmTextField.setStyle(confirmTextField.getStyle() +
                    "-fx-border-color: #EF4444; -fx-border-radius: 10;");
            return;
        }

        registerBtn.setDisable(true);
        registerBtn.setText("Creando cuenta...");

        core.api.AuthApi api = ApiClient.getClient().create(core.api.AuthApi.class);
        core.dto.RegistroRequest req = new core.dto.RegistroRequest(nombre, email, password);

        api.registro(req).enqueue(new Callback<core.dto.UsuarioDto>() {
            @Override
            public void onResponse(Call<core.dto.UsuarioDto> call,
                                   Response<core.dto.UsuarioDto> res) {
                Platform.runLater(() -> {
                    registerBtn.setDisable(false);
                    registerBtn.setText("Crear Cuenta");
                    if (res.isSuccessful()) {
                        try { main.loadLogin(); } catch (Exception ex) { ex.printStackTrace(); }
                    } else {
                        emailField.setStyle(emailField.getStyle() +
                                "-fx-border-color: #EF4444; -fx-border-radius: 10;");
                    }
                });
            }

            @Override
            public void onFailure(Call<core.dto.UsuarioDto> call, Throwable t) {
                Platform.runLater(() -> {
                    registerBtn.setDisable(false);
                    registerBtn.setText("Crear Cuenta");
                });
            }
        });
    }

    private void setupZoom() {
        zoomInBtn.setOnAction(e -> {
            double next = Math.max(MIN_DIVIDER, rootPane.getDividerPositions()[0] - 0.05);
            rootPane.setDividerPositions(next);
            applyZoom(next);
        });
        zoomOutBtn.setOnAction(e -> {
            double next = Math.min(MAX_DIVIDER, rootPane.getDividerPositions()[0] + 0.05);
            rootPane.setDividerPositions(next);
            applyZoom(next);
        });
        rootPane.getDividers().get(0).positionProperty().addListener((obs, o, n) -> {
            double pos = Math.max(MIN_DIVIDER, Math.min(MAX_DIVIDER, n.doubleValue()));
            if (Math.abs(pos - n.doubleValue()) > 0.0001) rootPane.setDividerPositions(pos);
            applyZoom(pos);
        });
    }

    private void applyZoom(double dividerPos) {
        double clamped  = Math.max(MIN_DIVIDER, Math.min(MAX_DIVIDER, dividerPos));
        double progress = (MAX_DIVIDER - clamped) / (MAX_DIVIDER - MIN_DIVIDER);
        double boost    = Math.pow(progress, 0.85);

        double titleSize      = 26 + boost * 18;
        double labelSize      = 13 + boost * 7;
        double fieldTextSize  = 15 + boost * 6;
        double linkSize       = 13 + boost * 5;
        double fieldHeight    = 55 + boost * 18;
        double fieldRadius    = 10 + boost * 2;
        double contentWidth   = 600 + boost * 180;
        double contentSpacing = 18 + boost * 6;
        double blockSpacing   = 6  + boost * 2;
        double linkSpacing    = 8  + boost * 3;

        contentBox.setMaxWidth(contentWidth);
        contentBox.setSpacing(contentSpacing);
        nameBlock.setSpacing(blockSpacing);
        emailBlock.setSpacing(blockSpacing);
        passBlock.setSpacing(blockSpacing);
        confirmBlock.setSpacing(blockSpacing);
        linksBox.setSpacing(linkSpacing);

        titleLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: " + titleSize + "px;");
        nameLabel.setStyle("-fx-text-fill: #CCCCCC; -fx-font-size: " + labelSize + "px;");
        emailLabel.setStyle("-fx-text-fill: #CCCCCC; -fx-font-size: " + labelSize + "px;");
        passLabel.setStyle("-fx-text-fill: #CCCCCC; -fx-font-size: " + labelSize + "px;");
        confirmLabel.setStyle("-fx-text-fill: #CCCCCC; -fx-font-size: " + labelSize + "px;");

        String fieldStyle = "-fx-background-color: #2A2A2A; -fx-text-fill: white;" +
                "-fx-prompt-text-fill: #8A8A8A; -fx-font-size: " + fieldTextSize + "px;" +
                "-fx-background-radius: " + fieldRadius + ";";

        nameField.setPrefHeight(fieldHeight);         nameField.setStyle(fieldStyle);
        emailField.setPrefHeight(fieldHeight);        emailField.setStyle(fieldStyle);
        passField.setPrefHeight(fieldHeight);         passField.setStyle(fieldStyle);
        confirmField.setPrefHeight(fieldHeight);      confirmField.setStyle(fieldStyle);
        passTextField.setPrefHeight(fieldHeight);     passTextField.setStyle(fieldStyle);
        confirmTextField.setPrefHeight(fieldHeight);  confirmTextField.setStyle(fieldStyle);
        registerBtn.setPrefHeight(fieldHeight);
        togglePasswordBtn.setPrefHeight(fieldHeight);
        toggleConfirmBtn.setPrefHeight(fieldHeight);

        String btnStyle = "-fx-background-color: #6366F1; -fx-text-fill: white;" +
                "-fx-font-weight: bold; -fx-font-size: " + fieldTextSize + "px;" +
                "-fx-background-radius: " + fieldRadius + ";";
        registerBtn.setStyle(btnStyle);

        String toggleStyle = "-fx-background-color: #2A2A2A; -fx-text-fill: white;" +
                "-fx-font-size: " + fieldTextSize + "px; -fx-background-radius: " + fieldRadius + ";";
        togglePasswordBtn.setStyle(toggleStyle);
        toggleConfirmBtn.setStyle(toggleStyle);

        loginLink.setStyle("-fx-text-fill: #6366F1; -fx-font-weight: bold; -fx-font-size: " + linkSize + "px;");
        footerLabel.setStyle("-fx-text-fill: #666666; -fx-font-size: 12px;");
    }

    private void enableFields() {
        nameField.setDisable(false);         nameField.setEditable(true);
        emailField.setDisable(false);        emailField.setEditable(true);
        passField.setDisable(false);         passField.setEditable(true);
        confirmField.setDisable(false);      confirmField.setEditable(true);
        passTextField.setDisable(false);     passTextField.setEditable(true);
        confirmTextField.setDisable(false);  confirmTextField.setEditable(true);
    }
}