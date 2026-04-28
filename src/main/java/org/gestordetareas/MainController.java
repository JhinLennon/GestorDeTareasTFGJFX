package org.gestordetareas;

import core.api.ApiClient;
import core.api.TareaApi;
import core.api.TipoTareaApi;
import core.dto.TareaDto;
import core.dto.TipoTareaDto;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;
import java.util.stream.Collectors;

public class MainController {

    @FXML private Label lblUsername;
    @FXML private Label avatarInitials;
    @FXML private Circle avatarCircle;
    @FXML private Hyperlink linkVerPerfil;

    @FXML private Button btnTodas;
    @FXML private Button btnPendientes;
    @FXML private Button btnCompletadas;

    @FXML private ListView<TipoTareaDto> listCategorias;

    @FXML private TextField searchField;
    @FXML private Label lblTituloSeccion;

    @FXML private TableView<TareaDto> tablaTareas;
    @FXML private TableColumn<TareaDto, Boolean>  colEstado;
    @FXML private TableColumn<TareaDto, String>   colTitulo;
    @FXML private TableColumn<TareaDto, String>   colCategoria;
    @FXML private TableColumn<TareaDto, String>   colFecha;
    @FXML private TableColumn<TareaDto, String>   colDescripcion;
    @FXML private TableColumn<TareaDto, Void>     colAcciones;

    @FXML private Label lblTotal;
    @FXML private Label lblPendientes;
    @FXML private Label lblCompletadas;

    private final TareaApi tareaApi = ApiClient.getClient().create(TareaApi.class);
    private final TipoTareaApi tipoApi = ApiClient.getClient().create(TipoTareaApi.class);

    private ObservableList<TareaDto> todasLasTareas = FXCollections.observableArrayList();
    private ObservableList<TareaDto> tareasMostradas = FXCollections.observableArrayList();

    private String filtroActual = "todas";
    private Long categoriaFiltro = null;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarCategorias();
        cargarPerfil();
        cargarTareas();
    }

    // ── TABLA ──────────────────────────────────────────────

    private void configurarTabla() {
        tablaTareas.setEditable(true);

        // Columna estado (checkbox)
        colEstado.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleBooleanProperty(
                        cell.getValue().isCompletada()
                ).asObject()
        );
        colEstado.setCellFactory(col -> new TableCell<>() {
            private final CheckBox check = new CheckBox();
            {
                check.setStyle("-fx-accent: #6366F1;");
                check.setOnAction(e -> {
                    TareaDto t = getTableView().getItems().get(getIndex());
                    confirmarToggle(t);
                    check.setSelected(t.isCompletada()); // revertir hasta confirmación
                });
            }
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    check.setSelected(item);
                    setGraphic(check);
                }
            }
        });

        // Columna título
        colTitulo.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTitulo())
        );
        colTitulo.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    TareaDto t = getTableView().getItems().get(getIndex());
                    setText(item);
                    if (t.isCompletada()) {
                        setStyle("-fx-text-fill: #6B7280;" +
                                "-fx-strikethrough: true;");
                    } else {
                        setStyle("-fx-text-fill: #E5E7EB;" +
                                "-fx-font-weight: bold;");
                    }
                }
            }
        });

        // Columna categoría con badge de color
        colCategoria.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getTipoTareaNombre() != null
                                ? cell.getValue().getTipoTareaNombre()
                                : "—"
                )
        );
        colCategoria.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.equals("—")) {
                    setText(null);
                    setGraphic(null);
                } else {
                    TareaDto t = getTableView().getItems().get(getIndex());
                    Label badge = new Label(item);
                    badge.getStyleClass().add("categoria-badge");
                    try {
                        String hex = t.getTipoTareaColor();
                        badge.setStyle("-fx-background-color: " + hex + ";");
                    } catch (Exception e) {
                        badge.setStyle("-fx-background-color: #6366F1;");
                    }
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        // Columna fecha
        colFecha.setCellValueFactory(cell -> {
            String fecha = cell.getValue().getFecha();
            if (fecha != null && fecha.contains("-")) {
                String[] p = fecha.split("-");
                return new SimpleStringProperty(p[2] + "/" + p[1] + "/" + p[0]);
            }
            return new SimpleStringProperty("—");
        });

        // Columna descripción
        colDescripcion.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getDescripcion() != null
                                ? cell.getValue().getDescripcion()
                                : "—"
                )
        );

        // Columna acciones
        colAcciones.setCellFactory(col -> new TableCell<>() {
            private final Button btnEditar   = new Button("✏️");
            private final Button btnEliminar = new Button("🗑️");
            private final HBox   box         = new HBox(6, btnEditar, btnEliminar);

            {
                btnEditar.setStyle("-fx-background-color: #2A2A2A;" +
                        "-fx-text-fill: white; -fx-cursor: hand;" +
                        "-fx-background-radius: 6; -fx-padding: 4 8 4 8;");
                btnEliminar.setStyle("-fx-background-color: #2A2A2A;" +
                        "-fx-text-fill: #F87171; -fx-cursor: hand;" +
                        "-fx-background-radius: 6; -fx-padding: 4 8 4 8;");
                box.setPadding(new Insets(2, 0, 2, 0));

                btnEditar.setOnAction(e -> {
                    TareaDto t = getTableView().getItems().get(getIndex());
                    mostrarDialogoEditar(t);
                });

                btnEliminar.setOnAction(e -> {
                    TareaDto t = getTableView().getItems().get(getIndex());
                    confirmarEliminar(t);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        tablaTareas.setItems(tareasMostradas);
    }

    // ── CATEGORÍAS EN SIDEBAR ──────────────────────────────

    private void configurarCategorias() {
        listCategorias.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(TipoTareaDto item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    HBox row = new HBox(8);
                    row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

                    // Círculo de color
                    Circle circulo = new Circle(6);
                    try {
                        circulo.setFill(Color.web(item.getColor()));
                    } catch (Exception e) {
                        circulo.setFill(Color.web("#6366F1"));
                    }

                    Label nombre = new Label(item.getNombre());
                    nombre.setStyle("-fx-text-fill: #D1D5DB; -fx-font-size: 13px;");

                    row.getChildren().addAll(circulo, nombre);
                    setGraphic(row);
                    setText(null);
                }
            }
        });

        listCategorias.getSelectionModel().selectedItemProperty().addListener(
                (obs, prev, sel) -> {
                    if (sel != null) {
                        categoriaFiltro = sel.getId();
                        lblTituloSeccion.setText(sel.getNombre());
                        aplicarFiltro();
                    }
                }
        );

        cargarCategorias();
    }

    private void cargarCategorias() {
        tipoApi.listar().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<TipoTareaDto>> call,
                                   Response<List<TipoTareaDto>> res) {
                if (res.isSuccessful() && res.body() != null) {
                    Platform.runLater(() ->
                            listCategorias.setItems(
                                    FXCollections.observableArrayList(res.body())
                            )
                    );
                }
            }
            @Override
            public void onFailure(Call<List<TipoTareaDto>> call, Throwable t) {}
        });
    }

    // ── CARGAR Y FILTRAR TAREAS ────────────────────────────

    private void cargarTareas() {
        tareaApi.getTareas().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<TareaDto>> call,
                                   Response<List<TareaDto>> res) {
                if (res.isSuccessful() && res.body() != null) {
                    Platform.runLater(() -> {
                        todasLasTareas.setAll(res.body());
                        aplicarFiltro();
                        actualizarEstadisticas();
                    });
                }
            }
            @Override
            public void onFailure(Call<List<TareaDto>> call, Throwable t) {
                Platform.runLater(() ->
                        mostrarAlerta("Error", "No se pudieron cargar las tareas.")
                );
            }
        });
    }

    private void aplicarFiltro() {
        String busqueda = searchField.getText().toLowerCase().trim();

        List<TareaDto> filtradas = todasLasTareas.stream()
                .filter(t -> {
                    // Filtro completada/pendiente
                    if (filtroActual.equals("pendientes") && t.isCompletada()) return false;
                    if (filtroActual.equals("completadas") && !t.isCompletada()) return false;
                    // Filtro categoría
                    if (categoriaFiltro != null &&
                            !categoriaFiltro.equals(t.getTipoTareaId())) return false;
                    // Filtro búsqueda
                    if (!busqueda.isEmpty() &&
                            !t.getTitulo().toLowerCase().contains(busqueda)) return false;
                    return true;
                })
                .collect(Collectors.toList());

        tareasMostradas.setAll(filtradas);
        actualizarEstadisticas();
    }

    private void actualizarEstadisticas() {
        long total       = todasLasTareas.size();
        long completadas = todasLasTareas.stream().filter(TareaDto::isCompletada).count();
        long pendientes  = total - completadas;

        lblTotal.setText(total + " tareas");
        lblPendientes.setText(pendientes + " pendientes");
        lblCompletadas.setText(completadas + " completadas");
    }

    // ── FILTROS SIDEBAR ────────────────────────────────────

    @FXML private void onFiltroTodas() {
        filtroActual = "todas";
        categoriaFiltro = null;
        lblTituloSeccion.setText("Mis Tareas");
        listCategorias.getSelectionModel().clearSelection();
        marcarFiltroActivo(btnTodas);
        aplicarFiltro();
    }

    @FXML private void onFiltroPendientes() {
        filtroActual = "pendientes";
        categoriaFiltro = null;
        lblTituloSeccion.setText("No completadas");
        listCategorias.getSelectionModel().clearSelection();
        marcarFiltroActivo(btnPendientes);
        aplicarFiltro();
    }

    @FXML private void onFiltroCompletadas() {
        filtroActual = "completadas";
        categoriaFiltro = null;
        lblTituloSeccion.setText("Completadas");
        listCategorias.getSelectionModel().clearSelection();
        marcarFiltroActivo(btnCompletadas);
        aplicarFiltro();
    }

    private void marcarFiltroActivo(Button activo) {
        btnTodas.getStyleClass().remove("sidebar-btn-active");
        btnPendientes.getStyleClass().remove("sidebar-btn-active");
        btnCompletadas.getStyleClass().remove("sidebar-btn-active");
        activo.getStyleClass().add("sidebar-btn-active");
    }

    // ── BÚSQUEDA ───────────────────────────────────────────

    @FXML private void onBuscar() {
        aplicarFiltro();
    }

    // ── NUEVA TAREA ────────────────────────────────────────

    @FXML private void onNuevaTarea() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nueva Tarea");
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("style.css").toExternalForm()
        );

        ButtonType btnCrear = new ButtonType("Crear", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnCrear, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));
        grid.setStyle("-fx-background-color: #1E1E1E;");

        TextField fTitulo  = crearCampo("Título de la tarea...");
        TextField fDescr   = crearCampo("Descripción...");
        TextField fFecha   = crearCampo("yyyy-MM-dd");
        ComboBox<TipoTareaDto> cbCategoria = new ComboBox<>();
        cbCategoria.setMaxWidth(Double.MAX_VALUE);
        cbCategoria.setStyle("-fx-background-color: #2A2A2A;" +
                "-fx-text-fill: white; -fx-background-radius: 8;");
        cbCategoria.setItems(listCategorias.getItems());
        cbCategoria.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(TipoTareaDto item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Selecciona categoría" : item.getNombre());
                setStyle("-fx-text-fill: white;");
            }
        });

        grid.add(etiqueta("Título"), 0, 0);       grid.add(fTitulo,     1, 0);
        grid.add(etiqueta("Descripción"), 0, 1);  grid.add(fDescr,      1, 1);
        grid.add(etiqueta("Fecha límite"), 0, 2); grid.add(fFecha,      1, 2);
        grid.add(etiqueta("Categoría"), 0, 3);    grid.add(cbCategoria, 1, 3);
        GridPane.setHgrow(fTitulo, Priority.ALWAYS);
        GridPane.setHgrow(cbCategoria, Priority.ALWAYS);

        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(bt -> {
            if (bt == btnCrear) {
                Long tipoId = cbCategoria.getValue() != null
                        ? cbCategoria.getValue().getId() : null;
                core.dto.CrearTareaRequest req = new core.dto.CrearTareaRequest(
                        fTitulo.getText().trim(),
                        fDescr.getText().trim(),
                        fFecha.getText().trim(),
                        tipoId
                );
                tareaApi.crearTarea(req).enqueue(new Callback<>() {
                    @Override
                    public void onResponse(Call<TareaDto> call, Response<TareaDto> res) {
                        if (res.isSuccessful()) Platform.runLater(() -> cargarTareas());
                    }
                    @Override public void onFailure(Call<TareaDto> call, Throwable t) {}
                });
            }
        });
    }

    // ── EDITAR TAREA ───────────────────────────────────────

    private void mostrarDialogoEditar(TareaDto tarea) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Editar Tarea");
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("style.css").toExternalForm()
        );

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));
        grid.setStyle("-fx-background-color: #1E1E1E;");

        TextField fTitulo = crearCampo(tarea.getTitulo());
        fTitulo.setText(tarea.getTitulo());
        TextField fDescr = crearCampo("");
        fDescr.setText(tarea.getDescripcion() != null ? tarea.getDescripcion() : "");
        TextField fFecha = crearCampo("yyyy-MM-dd");
        fFecha.setText(tarea.getFecha() != null ? tarea.getFecha() : "");

        grid.add(etiqueta("Título"), 0, 0);       grid.add(fTitulo, 1, 0);
        grid.add(etiqueta("Descripción"), 0, 1);  grid.add(fDescr,  1, 1);
        grid.add(etiqueta("Fecha límite"), 0, 2); grid.add(fFecha,  1, 2);
        GridPane.setHgrow(fTitulo, Priority.ALWAYS);

        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(bt -> {
            if (bt == btnGuardar) {
                core.dto.ActualizarTareaRequest req = new core.dto.ActualizarTareaRequest(
                        fTitulo.getText().trim(),
                        fDescr.getText().trim(),
                        fFecha.getText().trim()
                );
                tareaApi.actualizarTarea(tarea.getId(), req).enqueue(new Callback<>() {
                    @Override
                    public void onResponse(Call<TareaDto> call, Response<TareaDto> res) {
                        if (res.isSuccessful()) Platform.runLater(() -> cargarTareas());
                    }
                    @Override public void onFailure(Call<TareaDto> call, Throwable t) {}
                });
            }
        });
    }

    // ── TOGGLE COMPLETAR ───────────────────────────────────

    private void confirmarToggle(TareaDto t) {
        String msg = t.isCompletada()
                ? "¿Quieres reabrir esta tarea?"
                : "¿Quieres marcar esta tarea como completada?";

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, msg,
                ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        alert.getDialogPane().getStylesheets().add(
                getClass().getResource("style.css").toExternalForm()
        );

        alert.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                Call<Void> call = t.isCompletada()
                        ? tareaApi.reabrir(t.getId())
                        : tareaApi.completar(t.getId());
                call.enqueue(new Callback<>() {
                    @Override
                    public void onResponse(Call<Void> c, Response<Void> res) {
                        if (res.isSuccessful()) Platform.runLater(() -> cargarTareas());
                    }
                    @Override public void onFailure(Call<Void> c, Throwable t2) {}
                });
            }
        });
    }

    // ── ELIMINAR ───────────────────────────────────────────

    private void confirmarEliminar(TareaDto t) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que quieres eliminar \"" + t.getTitulo() + "\"?",
                ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        alert.getDialogPane().getStylesheets().add(
                getClass().getResource("style.css").toExternalForm()
        );

        alert.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                tareaApi.eliminar(t.getId()).enqueue(new Callback<>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> res) {
                        if (res.isSuccessful()) Platform.runLater(() -> cargarTareas());
                    }
                    @Override public void onFailure(Call<Void> call, Throwable t2) {}
                });
            }
        });
    }

    // ── PERFIL ─────────────────────────────────────────────

    private void cargarPerfil() {
        core.api.UsuarioApi usuarioApi =
                ApiClient.getClient().create(core.api.UsuarioApi.class);
        usuarioApi.getUsuarioActual().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<core.dto.UsuarioDto> call,
                                   Response<core.dto.UsuarioDto> res) {
                if (res.isSuccessful() && res.body() != null) {
                    Platform.runLater(() -> {
                        String name = res.body().getUsername();
                        lblUsername.setText(name);
                        if (name.length() >= 2)
                            avatarInitials.setText(
                                    name.substring(0, 2).toUpperCase()
                            );
                    });
                }
            }
            @Override public void onFailure(Call<core.dto.UsuarioDto> call, Throwable t) {}
        });
    }

    @FXML private void onConfiguracion() {
        mostrarAlerta("Configuración", "Próximamente.");
    }

    @FXML private void onLogout() {
        SessionManager.borrar();
        try {
            new Main().loadLoginPublic(
                    (javafx.stage.Stage) tablaTareas.getScene().getWindow()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ── UTILIDADES ─────────────────────────────────────────

    private TextField crearCampo(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color: #2A2A2A; -fx-text-fill: white;" +
                "-fx-prompt-text-fill: #6B7280; -fx-background-radius: 8;" +
                "-fx-padding: 8 12 8 12; -fx-border-width: 0;");
        tf.setPrefWidth(300);
        return tf;
    }

    private Label etiqueta(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-text-fill: #9CA3AF; -fx-font-size: 13px;");
        return l;
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, mensaje, ButtonType.OK);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}