package org.gestordetareas.controllers;

import core.api.ApiClient;
import core.security.TokenManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.gestordetareas.Main;
import org.gestordetareas.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginController {

    private static final double MIN_DIVIDER = 0.25;
    private static final double MAX_DIVIDER = 0.50;

    private Stage stage;
    private Main  main;

    @FXML private SplitPane   rootPane;
    @FXML private Button      zoomInBtn, zoomOutBtn, loginBtn, togglePasswordBtn;
    @FXML private VBox        contentBox, nameBlock, passBlock, linksBox;
    @FXML private Label       titleLabel, nameLabel, passLabel,
            registerLabel, forgotLabel, footerLabel;
    @FXML private TextField   nameField, passTextField;
    @FXML private PasswordField passField;
    @FXML private CheckBox    checkBox;

    // ── llamado desde Main tras cargar el FXML ──
    public void init(Stage stage, Main main) {
        this.stage = stage;
        this.main  = main;
    }

    @FXML
    public void initialize() {
        setupZoom();

        togglePasswordBtn.setOnAction(e -> togglePassword());
        loginBtn.setOnAction(e -> doLogin());

        registerLabel.setCursor(Cursor.HAND);
        registerLabel.setOnMouseClicked(e -> {
            try { main.loadRegister(); } catch (Exception ex) { ex.printStackTrace(); }
        });

        forgotLabel.setCursor(Cursor.HAND);
        forgotLabel.setOnMouseClicked(e -> {
            try {
                new ForgotPasswordController().open(stage);
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        Platform.runLater(() -> {
            enableFields();
            rootPane.setDividerPositions(MAX_DIVIDER);
            applyZoom(MAX_DIVIDER);
        });
    }

    private void togglePassword() {
        if (passField.isVisible()) {
            passTextField.setText(passField.getText());
            passField.setVisible(false);    passField.setManaged(false);
            passTextField.setVisible(true); passTextField.setManaged(true);
            togglePasswordBtn.setText("🙈");
        } else {
            passField.setText(passTextField.getText());
            passTextField.setVisible(false); passTextField.setManaged(false);
            passField.setVisible(true);      passField.setManaged(true);
            togglePasswordBtn.setText("👁");
        }
    }

    private void doLogin() {
        String password = passField.isVisible() ? passField.getText() : passTextField.getText();
        String usuario  = nameField.getText().trim();

        if (usuario.isEmpty() || password.isEmpty()) {
            if (usuario.isEmpty())
                nameField.setStyle(nameField.getStyle() +
                        "-fx-border-color: #EF4444; -fx-border-radius: 10;");
            if (password.isEmpty())
                passField.setStyle(passField.getStyle() +
                        "-fx-border-color: #EF4444; -fx-border-radius: 10;");
            return;
        }

        loginBtn.setDisable(true);
        loginBtn.setText("Entrando...");

        core.api.AuthApi api = ApiClient.getClient().create(core.api.AuthApi.class);
        core.dto.LoginRequest req = new core.dto.LoginRequest(usuario, password);

        api.login(req).enqueue(new Callback<core.dto.LoginResponse>() {
            @Override
            public void onResponse(Call<core.dto.LoginResponse> call,
                                   Response<core.dto.LoginResponse> res) {
                Platform.runLater(() -> {
                    loginBtn.setDisable(false);
                    loginBtn.setText("Iniciar Sesión");

                    if (res.isSuccessful() && res.body() != null) {
                        String token = res.body().getToken();
                        if (checkBox.isSelected()) SessionManager.guardar(token);
                        else TokenManager.saveToken(token);
                        try { main.loadMain(); } catch (Exception ex) { ex.printStackTrace(); }
                    } else {
                        nameField.setStyle(nameField.getStyle() +
                                "-fx-border-color: #EF4444; -fx-border-radius: 10;");
                        passField.setStyle(passField.getStyle() +
                                "-fx-border-color: #EF4444; -fx-border-radius: 10;");
                    }
                });
            }

            @Override
            public void onFailure(Call<core.dto.LoginResponse> call, Throwable t) {
                Platform.runLater(() -> {
                    loginBtn.setDisable(false);
                    loginBtn.setText("Iniciar Sesión");
                    nameField.setStyle(nameField.getStyle() +
                            "-fx-border-color: #EAB308; -fx-border-radius: 10;");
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
        double checkSize      = 13 + boost * 5;
        double linkSize       = 13 + boost * 5;
        double fieldHeight    = 55 + boost * 18;
        double contentWidth   = 600 + boost * 180;
        double contentSpacing = 18 + boost * 6;
        double blockSpacing   = 6  + boost * 2;
        double linkSpacing    = 8  + boost * 3;

        // Layout
        contentBox.setMaxWidth(contentWidth);
        contentBox.setSpacing(contentSpacing);
        nameBlock.setSpacing(blockSpacing);
        passBlock.setSpacing(blockSpacing);
        linksBox.setSpacing(linkSpacing);

        // Solo font-size — los colores vienen del CSS
        titleLabel.setStyle("-fx-font-size: " + titleSize + "px;");
        nameLabel.setStyle("-fx-font-size: " + labelSize + "px;");
        passLabel.setStyle("-fx-font-size: " + labelSize + "px;");
        registerLabel.setStyle("-fx-font-size: " + linkSize + "px;");
        forgotLabel.setStyle("-fx-font-size: " + (linkSize - 1) + "px;");
        checkBox.setStyle("-fx-font-size: " + checkSize + "px;");

        // Altura y font-size de campos y botones
        nameField.setPrefHeight(fieldHeight);
        nameField.setStyle("-fx-font-size: " + fieldTextSize + "px;");
        passField.setPrefHeight(fieldHeight);
        passField.setStyle("-fx-font-size: " + fieldTextSize + "px;");
        passTextField.setPrefHeight(fieldHeight);
        passTextField.setStyle("-fx-font-size: " + fieldTextSize + "px;");
        loginBtn.setPrefHeight(fieldHeight);
        loginBtn.setStyle("-fx-font-size: " + fieldTextSize + "px;");
        togglePasswordBtn.setPrefHeight(fieldHeight);
        togglePasswordBtn.setStyle("-fx-font-size: " + fieldTextSize + "px;");
    }

    private void enableFields() {
        nameField.setDisable(false);      nameField.setEditable(true);
        passField.setDisable(false);      passField.setEditable(true);
        passTextField.setDisable(false);  passTextField.setEditable(true);
        loginBtn.setFocusTraversable(true);
    }
}