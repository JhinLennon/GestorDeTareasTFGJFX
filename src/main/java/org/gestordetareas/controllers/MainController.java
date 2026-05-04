package org.gestordetareas.controllers;

import core.api.ApiClient;
import core.api.TareaApi;
import core.api.TipoTareaApi;
import core.dto.TareaDto;
import core.dto.TipoTareaDto;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import org.gestordetareas.Main;
import org.gestordetareas.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;
import java.util.stream.Collectors;

public class MainController {

    @FXML private Label         lblUsername;
    @FXML private Label         avatarInitials;
    @FXML private Hyperlink     linkVerPerfil;
    @FXML private Button        btnTodas;
    @FXML private Button        btnPendientes;
    @FXML private Button        btnCompletadas;
    @FXML private ListView<TipoTareaDto> listCategorias;
    @FXML private TextField     searchField;
    @FXML private Label         lblTituloSeccion;
    @FXML private ListView<TareaDto> listaTareas;
    @FXML private Label         lblTotal;
    @FXML private Label         lblPendientes;
    @FXML private Label         lblCompletadas;

    private Stage  stage;
    private Main   main;
    private double dragOffsetX, dragOffsetY;

    private final TareaApi    tareaApi = ApiClient.getClient().create(TareaApi.class);
    private final TipoTareaApi tipoApi = ApiClient.getClient().create(TipoTareaApi.class);

    private final ObservableList<TareaDto> todasLasTareas  = FXCollections.observableArrayList();
    private final ObservableList<TareaDto> tareasMostradas = FXCollections.observableArrayList();

    private String filtroActual    = "todas";
    private Long   categoriaFiltro = null;

    // =========================================================
    // INIT
    // =========================================================
    public void init(Stage stage, Main main) {
        this.stage = stage;
        this.main  = main;
    }

    @FXML
    public void initialize() {
        configurarLista();
        configurarCategorias();
        cargarPerfil();
        cargarTareas();
    }

    // =========================================================
    // TITLE BAR
    // =========================================================
    @FXML
    private void onTitleBarPressed(javafx.scene.input.MouseEvent e) {
        Stage s = (Stage) listaTareas.getScene().getWindow();
        dragOffsetX = e.getScreenX() - s.getX();
        dragOffsetY = e.getScreenY() - s.getY();
    }

    @FXML
    private void onTitleBarDragged(javafx.scene.input.MouseEvent e) {
        Stage s = (Stage) listaTareas.getScene().getWindow();
        if (!s.isMaximized()) {
            s.setX(e.getScreenX() - dragOffsetX);
            s.setY(e.getScreenY() - dragOffsetY);
        }
    }

    @FXML private void onMinimize() {
        ((Stage) listaTareas.getScene().getWindow()).setIconified(true);
    }

    @FXML private void onMaximize() {
        Stage s = (Stage) listaTareas.getScene().getWindow();
        s.setMaximized(!s.isMaximized());
    }

    @FXML private void onClose() {
        ((Stage) listaTareas.getScene().getWindow()).close();
    }

    @FXML private void onRefresh() {
        cargarTareas();
        cargarCategorias();
        cargarPerfil();
    }

    @FXML private void onVerPerfil() {
        new Alert(Alert.AlertType.INFORMATION, "Perfil próximamente.", ButtonType.OK).show();
    }

    // =========================================================
    // LISTA DE TARJETAS
    // =========================================================
    private void configurarLista() {
        listaTareas.setItems(tareasMostradas);
        listaTareas.setCellFactory(lv -> new ListCell<>() {

            @Override
            protected void updateItem(TareaDto t, boolean empty) {
                super.updateItem(t, empty);
                if (empty || t == null) {
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                    return;
                }

                String color = (t.getTipoTareaColor() != null) ? t.getTipoTareaColor() : "#6366F1";

                // ── Fecha ──
                VBox fechaBox = new VBox(2);
                fechaBox.setAlignment(Pos.CENTER);
                fechaBox.setMinWidth(72);
                fechaBox.setMaxWidth(72);
                fechaBox.setStyle("-fx-background-color: #2A2A2A;" +
                        "-fx-background-radius: 10 0 0 10;");

                Label lblDia = new Label("—");
                Label lblMes = new Label("—");
                lblDia.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");
                lblMes.setStyle("-fx-text-fill: #818CF8; -fx-font-size: 11px; -fx-font-weight: bold;");

                if (t.getFecha() != null && t.getFecha().contains("-")) {
                    String[] p = t.getFecha().split("-");
                    lblDia.setText(p[2]);
                    String[] meses = {"ENE","FEB","MAR","ABR","MAY","JUN",
                            "JUL","AGO","SEP","OCT","NOV","DIC"};
                    try { lblMes.setText(meses[Integer.parseInt(p[1]) - 1]); }
                    catch (Exception ignored) {}
                }
                fechaBox.getChildren().addAll(lblDia, lblMes);

                // ── Barra de color ──
                Region colorBar = new Region();
                colorBar.setMinWidth(5);
                colorBar.setMaxWidth(5);
                colorBar.setStyle("-fx-background-color: " + color + ";");

                // ── Contenido ──
                VBox contenido = new VBox(5);
                contenido.setPadding(new Insets(10, 12, 10, 14));
                HBox.setHgrow(contenido, Priority.ALWAYS);
                contenido.setAlignment(Pos.CENTER_LEFT);

                Label lblTitulo = new Label(t.getTitulo());
                lblTitulo.setMaxWidth(Double.MAX_VALUE);
                if (t.isCompletada()) {
                    lblTitulo.setStyle("-fx-text-fill: #6B7280; -fx-font-size: 14px;" +
                            "-fx-strikethrough: true;");
                } else {
                    lblTitulo.setStyle("-fx-text-fill: white; -fx-font-size: 14px;" +
                            "-fx-font-weight: bold;");
                }

                HBox infoRow = new HBox(8);
                infoRow.setAlignment(Pos.CENTER_LEFT);

                if (t.getTipoTareaNombre() != null) {
                    Label badge = new Label(t.getTipoTareaNombre());
                    badge.setStyle("-fx-background-color: " + color + ";" +
                            "-fx-text-fill: white; -fx-font-size: 10px;" +
                            "-fx-font-weight: bold; -fx-background-radius: 4;" +
                            "-fx-padding: 2 8 2 8;");
                    infoRow.getChildren().add(badge);
                }

                if (t.getDescripcion() != null && !t.getDescripcion().isEmpty()) {
                    Label lblDescr = new Label(t.getDescripcion());
                    lblDescr.setStyle("-fx-text-fill: #9CA3AF; -fx-font-size: 11px;");
                    lblDescr.setMaxWidth(500);
                    infoRow.getChildren().add(lblDescr);
                }

                contenido.getChildren().addAll(lblTitulo, infoRow);

                // ── Acciones ──
                VBox acciones = new VBox(6);
                acciones.setAlignment(Pos.CENTER);
                acciones.setPadding(new Insets(0, 14, 0, 10));
                acciones.setStyle("-fx-background-color: #252525;" +
                        "-fx-background-radius: 0 10 10 0;");

                CheckBox check = new CheckBox();
                check.setSelected(t.isCompletada());
                check.setStyle("-fx-accent: #6366F1;");
                check.setOnAction(e -> {
                    check.setSelected(t.isCompletada());
                    confirmarToggle(t);
                });

                String btnBase = "-fx-background-color: #2A2A2A;" +
                        "-fx-background-radius: 6; -fx-cursor: hand;" +
                        "-fx-padding: 4 10 4 10; -fx-min-width: 32px;";
                Button btnEditar   = new Button("✏");
                Button btnEliminar = new Button("🗑");
                btnEditar.setStyle(btnBase + "-fx-text-fill: white;");
                btnEliminar.setStyle(btnBase + "-fx-text-fill: #F87171;");

                btnEditar.setOnAction(e -> mostrarDialogoEditar(t));
                btnEliminar.setOnAction(e -> confirmarEliminar(t));

                acciones.getChildren().addAll(check, btnEditar, btnEliminar);

                // ── Tarjeta ──
                HBox card = new HBox();
                card.setStyle("-fx-background-color: #1E1E1E;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 4, 0, 0, 2);");
                card.setMinHeight(80);
                card.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(card, Priority.ALWAYS);
                card.getChildren().addAll(fechaBox, colorBar, contenido, acciones);

                HBox wrapper = new HBox(card);
                wrapper.setPadding(new Insets(4, 12, 4, 12));
                HBox.setHgrow(card, Priority.ALWAYS);

                setGraphic(wrapper);
                setStyle("-fx-background-color: transparent; -fx-padding: 0;");
            }
        });
    }

    // =========================================================
    // CATEGORÍAS
    // =========================================================
    private void configurarCategorias() {
        listCategorias.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(TipoTareaDto item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); setText(null); return; }
                HBox row = new HBox(8);
                row.setAlignment(Pos.CENTER_LEFT);
                Circle circulo = new Circle(6);
                try { circulo.setFill(Color.web(item.getColor())); }
                catch (Exception e) { circulo.setFill(Color.web("#6366F1")); }
                Label nombre = new Label(item.getNombre());
                nombre.setStyle("-fx-text-fill: #D1D5DB; -fx-font-size: 13px;");
                row.getChildren().addAll(circulo, nombre);
                setGraphic(row);
                setText(null);
            }
        });

        listCategorias.getSelectionModel().selectedItemProperty().addListener(
                (obs, prev, sel) -> {
                    if (sel != null) {
                        categoriaFiltro = sel.getId();
                        filtroActual = "todas";
                        lblTituloSeccion.setText(sel.getNombre());
                        marcarFiltroActivo(null);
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
                if (res.isSuccessful() && res.body() != null)
                    Platform.runLater(() ->
                            listCategorias.setItems(
                                    FXCollections.observableArrayList(res.body())
                            )
                    );
            }
            @Override public void onFailure(Call<List<TipoTareaDto>> call, Throwable t) {}
        });
    }

    // =========================================================
    // TAREAS
    // =========================================================
    private void cargarTareas() {
        tareaApi.getTareas().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<TareaDto>> call,
                                   Response<List<TareaDto>> res) {
                if (res.isSuccessful() && res.body() != null)
                    Platform.runLater(() -> {
                        todasLasTareas.setAll(res.body());
                        aplicarFiltro();
                        actualizarEstadisticas();
                    });
            }
            @Override
            public void onFailure(Call<List<TareaDto>> call, Throwable t) {
                Platform.runLater(() ->
                        new Alert(Alert.AlertType.ERROR,
                                "No se pudieron cargar las tareas.", ButtonType.OK).show()
                );
            }
        });
    }

    private void aplicarFiltro() {
        String busqueda = searchField.getText() != null
                ? searchField.getText().toLowerCase().trim() : "";

        List<TareaDto> filtradas = todasLasTareas.stream()
                .filter(t -> {
                    if (filtroActual.equals("pendientes")  &&  t.isCompletada()) return false;
                    if (filtroActual.equals("completadas") && !t.isCompletada()) return false;
                    if (categoriaFiltro != null &&
                            !categoriaFiltro.equals(t.getTipoTareaId())) return false;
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

    // =========================================================
    // FILTROS
    // =========================================================
    @FXML private void onFiltroTodas() {
        filtroActual = "todas"; categoriaFiltro = null;
        lblTituloSeccion.setText("Mis Tareas");
        listCategorias.getSelectionModel().clearSelection();
        marcarFiltroActivo(btnTodas);
        aplicarFiltro();
    }

    @FXML private void onFiltroPendientes() {
        filtroActual = "pendientes"; categoriaFiltro = null;
        lblTituloSeccion.setText("No completadas");
        listCategorias.getSelectionModel().clearSelection();
        marcarFiltroActivo(btnPendientes);
        aplicarFiltro();
    }

    @FXML private void onFiltroCompletadas() {
        filtroActual = "completadas"; categoriaFiltro = null;
        lblTituloSeccion.setText("Completadas");
        listCategorias.getSelectionModel().clearSelection();
        marcarFiltroActivo(btnCompletadas);
        aplicarFiltro();
    }

    private void marcarFiltroActivo(Button activo) {
        btnTodas.getStyleClass().remove("sidebar-btn-active");
        btnPendientes.getStyleClass().remove("sidebar-btn-active");
        btnCompletadas.getStyleClass().remove("sidebar-btn-active");
        if (activo != null) activo.getStyleClass().add("sidebar-btn-active");
    }

    @FXML private void onBuscar() { aplicarFiltro(); }

    // =========================================================
    // NUEVA TAREA
    // =========================================================
    @FXML private void onNuevaTarea() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nueva Tarea");
        aplicarEstiloDialog(dialog);

        ButtonType btnCrear = new ButtonType("Crear", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnCrear, ButtonType.CANCEL);

        GridPane grid = crearGrid();
        TextField fTitulo = crearCampo("Título...");
        TextField fDescr  = crearCampo("Descripción...");
        TextField fFecha  = crearCampo("yyyy-MM-dd");

        ComboBox<TipoTareaDto> cbCategoria = new ComboBox<>(listCategorias.getItems());
        cbCategoria.setMaxWidth(Double.MAX_VALUE);
        cbCategoria.setStyle("-fx-background-color: #2A2A2A; -fx-background-radius: 8;");
        cbCategoria.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(TipoTareaDto item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Selecciona categoría" : item.getNombre());
                setStyle("-fx-text-fill: white;");
            }
        });
        cbCategoria.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(TipoTareaDto item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNombre());
                setStyle("-fx-text-fill: white; -fx-background-color: #2A2A2A;");
            }
        });

        grid.add(etiqueta("Título"),       0, 0); grid.add(fTitulo,     1, 0);
        grid.add(etiqueta("Descripción"),  0, 1); grid.add(fDescr,      1, 1);
        grid.add(etiqueta("Fecha límite"), 0, 2); grid.add(fFecha,      1, 2);
        grid.add(etiqueta("Categoría"),    0, 3); grid.add(cbCategoria, 1, 3);
        GridPane.setHgrow(fTitulo, Priority.ALWAYS);
        GridPane.setHgrow(cbCategoria, Priority.ALWAYS);

        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(bt -> {
            if (bt != btnCrear) return;
            Long tipoId = cbCategoria.getValue() != null
                    ? cbCategoria.getValue().getId() : null;
            core.dto.CrearTareaRequest req = new core.dto.CrearTareaRequest(
                    fTitulo.getText().trim(),
                    fDescr.getText().trim(),
                    fFecha.getText().trim(),
                    tipoId
            );
            tareaApi.crearTarea(req).enqueue(new Callback<>() {
                @Override public void onResponse(Call<TareaDto> c, Response<TareaDto> r) {
                    if (r.isSuccessful()) Platform.runLater(MainController.this::cargarTareas);
                }
                @Override public void onFailure(Call<TareaDto> c, Throwable t) {}
            });
        });
    }

    // =========================================================
    // EDITAR TAREA
    // =========================================================
    private void mostrarDialogoEditar(TareaDto tarea) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Editar Tarea");
        aplicarEstiloDialog(dialog);

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = crearGrid();
        TextField fTitulo = crearCampo("");
        fTitulo.setText(tarea.getTitulo());
        TextField fDescr = crearCampo("");
        fDescr.setText(tarea.getDescripcion() != null ? tarea.getDescripcion() : "");
        TextField fFecha = crearCampo("yyyy-MM-dd");
        fFecha.setText(tarea.getFecha() != null ? tarea.getFecha() : "");

        grid.add(etiqueta("Título"),       0, 0); grid.add(fTitulo, 1, 0);
        grid.add(etiqueta("Descripción"),  0, 1); grid.add(fDescr,  1, 1);
        grid.add(etiqueta("Fecha límite"), 0, 2); grid.add(fFecha,  1, 2);
        GridPane.setHgrow(fTitulo, Priority.ALWAYS);

        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(bt -> {
            if (bt != btnGuardar) return;
            core.dto.ActualizarTareaRequest req = new core.dto.ActualizarTareaRequest(
                    fTitulo.getText().trim(),
                    fDescr.getText().trim(),
                    fFecha.getText().trim()
            );
            tareaApi.actualizarTarea(tarea.getId(), req).enqueue(new Callback<>() {
                @Override public void onResponse(Call<TareaDto> c, Response<TareaDto> r) {
                    if (r.isSuccessful()) Platform.runLater(MainController.this::cargarTareas);
                }
                @Override public void onFailure(Call<TareaDto> c, Throwable t) {}
            });
        });
    }

    // =========================================================
    // TOGGLE COMPLETAR
    // =========================================================
    private void confirmarToggle(TareaDto t) {
        String msg = t.isCompletada()
                ? "¿Quieres reabrir esta tarea?"
                : "¿Quieres marcar esta tarea como completada?";
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, msg,
                ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        aplicarEstiloAlert(alert);
        alert.showAndWait().ifPresent(bt -> {
            if (bt != ButtonType.YES) return;
            Call<Void> call = t.isCompletada()
                    ? tareaApi.reabrir(t.getId())
                    : tareaApi.completar(t.getId());
            call.enqueue(new Callback<>() {
                @Override public void onResponse(Call<Void> c, Response<Void> r) {
                    if (r.isSuccessful()) Platform.runLater(MainController.this::cargarTareas);
                }
                @Override public void onFailure(Call<Void> c, Throwable t2) {}
            });
        });
    }

    // =========================================================
    // ELIMINAR
    // =========================================================
    private void confirmarEliminar(TareaDto t) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que quieres eliminar \"" + t.getTitulo() + "\"?",
                ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        aplicarEstiloAlert(alert);
        alert.showAndWait().ifPresent(bt -> {
            if (bt != ButtonType.YES) return;
            tareaApi.eliminar(t.getId()).enqueue(new Callback<>() {
                @Override public void onResponse(Call<Void> c, Response<Void> r) {
                    if (r.isSuccessful()) Platform.runLater(MainController.this::cargarTareas);
                }
                @Override public void onFailure(Call<Void> c, Throwable t2) {}
            });
        });
    }

    // =========================================================
    // PERFIL
    // =========================================================
    private void cargarPerfil() {
        core.api.UsuarioApi usuarioApi =
                ApiClient.getClient().create(core.api.UsuarioApi.class);
        usuarioApi.getUsuarioActual().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<core.dto.UsuarioDto> call,
                                   Response<core.dto.UsuarioDto> res) {
                if (res.isSuccessful() && res.body() != null)
                    Platform.runLater(() -> {
                        String name = res.body().getUsername();
                        lblUsername.setText(name);
                        if (name.length() >= 2)
                            avatarInitials.setText(name.substring(0, 2).toUpperCase());
                    });
            }
            @Override public void onFailure(Call<core.dto.UsuarioDto> c, Throwable t) {}
        });
    }

    // =========================================================
    // CERRAR SESIÓN
    // =========================================================
    @FXML
    private void onLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que quieres cerrar sesión?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        aplicarEstiloAlert(confirm);
        confirm.showAndWait().ifPresent(bt -> {
            if (bt != ButtonType.YES) return;
            SessionManager.borrar();
            try { main.loadLogin(); }
            catch (Exception e) { e.printStackTrace(); }
        });
    }

    // =========================================================
    // NUEVA CATEGORÍA
    // =========================================================
    @FXML
    private void onNuevaCategoria() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nueva Categoría");
        aplicarEstiloDialog(dialog);

        ButtonType btnCrear = new ButtonType("Crear", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnCrear, ButtonType.CANCEL);

        GridPane grid = crearGrid();
        TextField fNombre = crearCampo("Nombre de la categoría...");

        Label lblColorSel = new Label();
        lblColorSel.setStyle("-fx-background-color: #6366F1;" +
                "-fx-background-radius: 50%; -fx-min-width: 28px;" +
                "-fx-min-height: 28px; -fx-max-width: 28px; -fx-max-height: 28px;");

        String[] COLORES = {"#6366F1","#A855F7","#22C55E","#EC4899",
                "#EAB308","#EF4444","#3B82F6","#F97316"};
        final String[] colorSeleccionado = {COLORES[0]};

        HBox colores = new HBox(8);
        colores.setAlignment(Pos.CENTER_LEFT);
        for (String color : COLORES) {
            Label circulo = new Label();
            circulo.setStyle("-fx-background-color: " + color + ";" +
                    "-fx-background-radius: 50%; -fx-min-width: 28px;" +
                    "-fx-min-height: 28px; -fx-max-width: 28px; -fx-max-height: 28px;" +
                    "-fx-cursor: hand; -fx-opacity: 0.5;");
            circulo.setOnMouseClicked(e -> {
                colorSeleccionado[0] = color;
                lblColorSel.setStyle("-fx-background-color: " + color + ";" +
                        "-fx-background-radius: 50%; -fx-min-width: 28px;" +
                        "-fx-min-height: 28px; -fx-max-width: 28px; -fx-max-height: 28px;");
                colores.getChildren().forEach(n ->
                        n.setStyle(n.getStyle().replace("-fx-opacity: 1;", "-fx-opacity: 0.5;"))
                );
                circulo.setStyle(circulo.getStyle().replace("-fx-opacity: 0.5;", "-fx-opacity: 1;"));
            });
            colores.getChildren().add(circulo);
        }
        colores.getChildren().get(0).setStyle(
                colores.getChildren().get(0).getStyle()
                        .replace("-fx-opacity: 0.5;", "-fx-opacity: 1;")
        );

        HBox colorRow = new HBox(12, lblColorSel, colores);
        colorRow.setAlignment(Pos.CENTER_LEFT);

        grid.add(etiqueta("Nombre"), 0, 0); grid.add(fNombre,  1, 0);
        grid.add(etiqueta("Color"),  0, 1); grid.add(colorRow, 1, 1);
        GridPane.setHgrow(fNombre, Priority.ALWAYS);

        dialog.getDialogPane().setContent(grid);
        Platform.runLater(fNombre::requestFocus);

        dialog.showAndWait().ifPresent(bt -> {
            if (bt != btnCrear) return;
            String nombre = fNombre.getText().trim();
            if (nombre.isEmpty()) return;
            core.dto.CrearTipoTareaRequest req =
                    new core.dto.CrearTipoTareaRequest(nombre, "", colorSeleccionado[0]);
            tipoApi.crear(req).enqueue(new Callback<>() {
                @Override public void onResponse(Call<TipoTareaDto> c, Response<TipoTareaDto> r) {
                    if (r.isSuccessful()) Platform.runLater(MainController.this::cargarCategorias);
                    else Platform.runLater(() ->
                            new Alert(Alert.AlertType.ERROR, "Error " + r.code(), ButtonType.OK).show()
                    );
                }
                @Override public void onFailure(Call<TipoTareaDto> c, Throwable t) {
                    Platform.runLater(() ->
                            new Alert(Alert.AlertType.ERROR, "Error de conexión", ButtonType.OK).show()
                    );
                }
            });
        });
    }

    @FXML private void onConfiguracion() {
        new Alert(Alert.AlertType.INFORMATION, "Configuración próximamente.", ButtonType.OK).show();
    }

    // =========================================================
    // UTILIDADES
    // =========================================================
    private GridPane crearGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12);
        grid.setPadding(new Insets(20));
        grid.setStyle("-fx-background-color: #1E1E1E;");
        return grid;
    }

    private TextField crearCampo(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color: #2A2A2A; -fx-text-fill: white;" +
                "-fx-prompt-text-fill: #6B7280; -fx-background-radius: 8;" +
                "-fx-padding: 8 12 8 12; -fx-border-width: 0;");
        tf.setPrefWidth(320);
        return tf;
    }

    private Label etiqueta(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-text-fill: #9CA3AF; -fx-font-size: 13px;");
        return l;
    }

    private void aplicarEstiloDialog(Dialog<?> dialog) {
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/style.css").toExternalForm()
        );
        dialog.getDialogPane().setStyle("-fx-background-color: #1E1E1E;");
    }

    private void aplicarEstiloAlert(Alert alert) {
        alert.getDialogPane().getStylesheets().add(
                getClass().getResource("/style.css").toExternalForm()
        );
        alert.getDialogPane().setStyle("-fx-background-color: #1E1E1E;");
    }
}