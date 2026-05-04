package org.gestordetareas;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.gestordetareas.controllers.LoginController;
import org.gestordetareas.controllers.MainController;
import org.gestordetareas.controllers.RegisterController;

public class Main extends Application {

    private Stage stage;

    // =========================================================
    // INICIO
    // =========================================================
    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        if (SessionManager.haySesion()) {
            loadMain();
        } else {
            loadLogin();
        }
    }

    // =========================================================
    // NAVEGACIÓN
    // =========================================================
    public void loadLogin() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
        Parent root = loader.load();
        LoginController ctrl = loader.getController();
        ctrl.init(stage, this);
        setRoot(root);
    }

    public void loadRegister() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/register.fxml"));
        Parent root = loader.load();
        RegisterController ctrl = loader.getController();
        ctrl.init(stage, this);
        setRoot(root);
    }

    public void loadMain() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_view.fxml"));
        Parent root = loader.load();
        MainController ctrl = loader.getController();
        ctrl.init(stage, this);
        setRoot(root);
        stage.setTitle("Gestor de Tareas");
        stage.setMinWidth(800);
        stage.setMinHeight(500);
    }

    private void setRoot(Parent root) {
        if (stage.getScene() == null) {
            stage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/style.css").toExternalForm()
            );
            stage.setScene(scene);
            stage.setMaximized(true);
            stage.show();
        } else {
            stage.getScene().setRoot(root);
            // Asegura que el CSS sigue aplicado al cambiar de pantalla
            if (!stage.getScene().getStylesheets().contains(
                    getClass().getResource("/style.css").toExternalForm())) {
                stage.getScene().getStylesheets().add(
                        getClass().getResource("/style.css").toExternalForm()
                );
            }
        }

    }
    public static void main(String[] args) {
        launch(args);
    }
}