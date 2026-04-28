public class Main extends Application {

    private Stage stage;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        if (SessionManager.haySesion()) {
            loadMain();
        } else {
            loadLogin();
        }
    }

    public void loadMain() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_view.fxml"));
        Parent root = loader.load();
        setRoot(root);
        stage.setTitle("Gestor de Tareas");
        stage.setMinWidth(800);
        stage.setMinHeight(500);
    }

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

    private void setRoot(Parent root) {
        if (stage.getScene() == null) {
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
            stage.setScene(scene);
            stage.setMaximized(true);
            stage.show();
        } else {
            stage.getScene().setRoot(root);
        }
    }

    public static void main(String[] args) { launch(); }
}