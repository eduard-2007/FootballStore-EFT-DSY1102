package cl.duoc.footballstore.controller;

import cl.duoc.footballstore.dao.impl.ClienteDAOImpl;
import cl.duoc.footballstore.dao.impl.CotizacionDAOImpl;
import cl.duoc.footballstore.model.Cliente;
import cl.duoc.footballstore.model.Cotizacion;
import cl.duoc.footballstore.model.CotizacionCatalogo;
import cl.duoc.footballstore.model.CotizacionPersonalizada;
import cl.duoc.footballstore.model.EstadoCotizacion;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.StringConverter;

public class CotizacionController {

    // Controles del formulario
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<Cotizacion> cmbCotizacionCliente;
    @FXML private ImageView imgCamisetaCotizada;
    @FXML private Label lblDatosCamisetaCotizada;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtEquipo;
    @FXML private TextField txtTemporada;
    @FXML private ComboBox<String> cmbTalla;
    @FXML private TextField txtCantidad;

    @FXML private TextField txtNombreJugador;
    @FXML private TextField txtNumeroJugador;
    @FXML private TextField txtParches;

    @FXML private ComboBox<String> cmbVersion;
    @FXML private ComboBox<String> cmbEdicion;

    @FXML private Button btnSeleccionarImagen;
    @FXML private Label lblImagenSeleccionada;
    @FXML private ImageView imgVistaPrevia;

    @FXML private Button btnGuardar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnEliminar;

    // Buscador y filtros
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private ComboBox<String> cmbFiltroEstado;

    // Tabla
    @FXML private TableView<Cotizacion> tablaCotizaciones;
    @FXML private TableColumn<Cotizacion, String> colCodigo;
    @FXML private TableColumn<Cotizacion, String> colCliente;
    @FXML private TableColumn<Cotizacion, String> colTipo;
    @FXML private TableColumn<Cotizacion, String> colEquipo;
    @FXML private TableColumn<Cotizacion, String> colEstado;
    @FXML private TableColumn<Cotizacion, String> colTotal;

    // Indicadores
    @FXML private Label lblCantidadCotizaciones;
    @FXML private Label lblTotalCotizado;

    // DAO
    private final ClienteDAOImpl clienteDAO = new ClienteDAOImpl();
    private final CotizacionDAOImpl cotizacionDAO = new CotizacionDAOImpl();

    // Listas
    private final ObservableList<Cotizacion> listaCotizaciones =
            FXCollections.observableArrayList();

    private FilteredList<Cotizacion> cotizacionesFiltradas;

    // Control de edición
    private Cotizacion cotizacionEnEdicion;
    private boolean modoEdicion = false;

    // Imagen seleccionada
    private String rutaImagenSeleccionada;

    // Inicialización
    @FXML
    private void initialize() {

        configurarCombos();
        configurarTabla();
        cmbCotizacionCliente.setConverter(
                new StringConverter<Cotizacion>() {

                    @Override
                    public String toString(Cotizacion cotizacion) {
                        if (cotizacion == null) {
                            return "";
                        }

                        return cotizacion.getCodigo()
                                + " - "
                                + cotizacion.getEquipo();
                    }

                    @Override
                    public Cotizacion fromString(String texto) {
                        return null;
                    }
                }
        );

        cmbCliente.valueProperty().addListener(
                (observable, anterior, seleccionado) ->
                        cargarCotizacionesDelCliente(seleccionado)
        );

        cmbCotizacionCliente.valueProperty().addListener(
                (observable, anterior, seleccionada) ->
                        mostrarCamisetaCotizada(seleccionada)
        );

        cmbCotizacionCliente.valueProperty().addListener(
                (observable, anterior, seleccionada) ->
                        mostrarCamisetaCotizada(seleccionada)
        );

        cotizacionesFiltradas =
                new FilteredList<>(listaCotizaciones, cotizacion -> true);

        tablaCotizaciones.setItems(cotizacionesFiltradas);

        // Buscador
        txtBuscar.textProperty().addListener(
                (observable, anterior, nuevo) -> aplicarFiltros()
        );

        // Filtros
        cmbFiltroTipo.valueProperty().addListener(
                (observable, anterior, nuevo) -> aplicarFiltros()
        );

        cmbFiltroEstado.valueProperty().addListener(
                (observable, anterior, nuevo) -> aplicarFiltros()
        );

        // Cambio de tipo
        cmbTipo.valueProperty().addListener(
                (observable, anterior, nuevo) -> actualizarCamposPorTipo()
        );

        // Botones
        btnGuardar.setOnAction(event -> guardarOActualizar());
        btnLimpiar.setOnAction(event -> limpiarFormulario());
        btnEditar.setOnAction(event -> prepararEdicion());
        btnAvanzar.setOnAction(event -> avanzarEstado());
        btnEliminar.setOnAction(event -> eliminarCotizacion());

        btnSeleccionarImagen.setOnAction(
                event -> seleccionarImagen()
        );

        // Selección de tabla
        tablaCotizaciones.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionado) ->
                        actualizarBotonesSeleccion()
                );

        cargarClientes();
        cargarCotizaciones();


        actualizarCamposPorTipo();
        actualizarBotonesSeleccion();
    }

    // Configurar listas desplegables
    private void configurarCombos() {

        cmbTipo.getItems().addAll(
                "Catálogo",
                "Personalizada"
        );

        cmbTalla.getItems().addAll(
                "XS", "S", "M", "L", "XL", "XXL"
        );

        cmbVersion.getItems().addAll(
                "Primera",
                "Segunda",
                "Tercera"
        );

        cmbEdicion.getItems().addAll(
                "Jugador",
                "Aficionado"
        );

        cmbFiltroTipo.getItems().addAll(
                "Todos",
                "Catálogo",
                "Personalizada"
        );

        cmbFiltroEstado.getItems().add("Todos");

        for (EstadoCotizacion estado : EstadoCotizacion.values()) {
            cmbFiltroEstado.getItems().add(estado.getDescripcion());
        }

        cmbFiltroTipo.setValue("Todos");
        cmbFiltroEstado.setValue("Todos");
    }

    // Configurar columnas de la tabla
    private void configurarTabla() {
        tablaCotizaciones.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );
        colCodigo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getCodigo()
                )
        );

        colCliente.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getCliente().getNombre()
                )
        );

        colTipo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        obtenerTipo(dato.getValue())
                )
        );

        colEquipo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getEquipo()
                )
        );

        colEstado.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getEstado().getDescripcion()
                )
        );

        colTotal.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        formatearMoneda(dato.getValue().calcularTotal())
                )
        );

        // Colorear filas según su estado
        tablaCotizaciones.setRowFactory(tabla -> new TableRow<>() {

            @Override
            protected void updateItem(Cotizacion cotizacion, boolean vacia) {

                super.updateItem(cotizacion, vacia);

                if (vacia || cotizacion == null) {
                    setStyle("");
                    return;
                }

                switch (cotizacion.getEstado()) {

                    case COTIZADA ->
                            setStyle("-fx-background-color: #fff9e6;");

                    case ACEPTADA ->
                            setStyle("-fx-background-color: #eaf2ff;");

                    case EN_PREPARACION ->
                            setStyle("-fx-background-color: #f1eaff;");

                    case LISTA_PARA_ENTREGA ->
                            setStyle("-fx-background-color: #e5f5ec;");

                    case ENTREGADA ->
                            setStyle("-fx-background-color: #edf0f2;");
                }
            }
        });
    }

    // Cargar clientes desde SQLite
    private void cargarClientes() {

        try {
            cmbCliente.setItems(
                    FXCollections.observableArrayList(clienteDAO.listar())
            );

        } catch (SQLException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudieron cargar los clientes."
            );

            e.printStackTrace();
        }
    }

    // Cargar cotizaciones desde SQLite
    private void cargarCotizaciones() {

        try {

            listaCotizaciones.setAll(cotizacionDAO.listar());
            if (cmbCliente.getValue() != null) {
                cargarCotizacionesDelCliente(cmbCliente.getValue());
            }

            actualizarIndicadores();
            aplicarFiltros();

        } catch (SQLException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudieron cargar las cotizaciones."
            );

            e.printStackTrace();
        }
    }
    // Buscar cotizaciones del cliente seleccionado
    private void cargarCotizacionesDelCliente(Cliente cliente) {

        cmbCotizacionCliente.getItems().clear();
        cmbCotizacionCliente.setValue(null);

        imgCamisetaCotizada.setImage(null);

        if (cliente == null) {
            lblDatosCamisetaCotizada.setText(
                    "Selecciona un cliente."
            );
            return;
        }

        ObservableList<Cotizacion> cotizacionesCliente =
                FXCollections.observableArrayList();

        for (Cotizacion cotizacion : listaCotizaciones) {

            if (cotizacion.getCliente() != null
                    && cotizacion.getCliente().getIdCliente()
                    == cliente.getIdCliente()) {

                cotizacionesCliente.add(cotizacion);
            }
        }

        cmbCotizacionCliente.setItems(cotizacionesCliente);

        if (cotizacionesCliente.isEmpty()) {

            lblDatosCamisetaCotizada.setText(
                    "Este cliente no tiene cotizaciones."
            );

            return;
        }

        cmbCotizacionCliente.setValue(cotizacionesCliente.get(0));
    }

    // Mostrar la camiseta de la cotización seleccionada
    private void mostrarCamisetaCotizada(Cotizacion cotizacion) {

        imgCamisetaCotizada.setImage(null);

        if (cotizacion == null) {
            lblDatosCamisetaCotizada.setText(
                    "Selecciona una cotización."
            );
            return;
        }

        String detalles =
                "Código: " + cotizacion.getCodigo()
                        + "\nEquipo: " + cotizacion.getEquipo()
                        + "\nTemporada: " + cotizacion.getTemporada()
                        + "\nTalla: " + cotizacion.getTalla()
                        + "\nCantidad: " + cotizacion.getCantidad();

        lblDatosCamisetaCotizada.setText(detalles);

        String ruta = cotizacion.getRutaImagen();

        if (ruta == null || ruta.isBlank()) {
            lblDatosCamisetaCotizada.setText(
                    detalles + "\nNo tiene imagen registrada."
            );
            return;
        }

        File archivo = new File(ruta);

        if (!archivo.exists()) {
            lblDatosCamisetaCotizada.setText(
                    detalles + "\nNo se encontró la imagen."
            );
            return;
        }

        Image imagen = new Image(
                archivo.toURI().toString()
        );

        imgCamisetaCotizada.setImage(imagen);
    }


    
    // Actualizar indicadores
    private void actualizarIndicadores() {

        int cantidad = listaCotizaciones.size();
        int total = 0;

        for (Cotizacion cotizacion : listaCotizaciones) {
            total += cotizacion.calcularTotal();
        }

        lblCantidadCotizaciones.setText(
                cantidad + (cantidad == 1
                        ? " cotización"
                        : " cotizaciones")
        );

        lblTotalCotizado.setText(formatearMoneda(total));
    }

    // Aplicar búsqueda y filtros
    private void aplicarFiltros() {

        String busqueda = txtBuscar.getText() == null
                ? ""
                : txtBuscar.getText().trim().toLowerCase(Locale.ROOT);

        String tipoFiltro = cmbFiltroTipo.getValue();
        String estadoFiltro = cmbFiltroEstado.getValue();

        cotizacionesFiltradas.setPredicate(cotizacion -> {

            Cliente cliente = cotizacion.getCliente();

            String datosCliente = cliente.getNombre() + " "
                    + cliente.getCorreo() + " "
                    + cliente.getTelefono();

            boolean coincideBusqueda =
                    cotizacion.getCodigo().toLowerCase(Locale.ROOT)
                            .contains(busqueda)
                            || datosCliente.toLowerCase(Locale.ROOT)
                            .contains(busqueda);

            boolean coincideTipo =
                    tipoFiltro == null
                            || tipoFiltro.equals("Todos")
                            || tipoFiltro.equals(obtenerTipo(cotizacion));

            boolean coincideEstado =
                    estadoFiltro == null
                            || estadoFiltro.equals("Todos")
                            || estadoFiltro.equals(
                            cotizacion.getEstado().getDescripcion()
                    );

            return coincideBusqueda
                    && coincideTipo
                    && coincideEstado;
        });
    }

    // Habilitar campos según el tipo de cotización
    private void actualizarCamposPorTipo() {

        boolean catalogo = "Catálogo".equals(cmbTipo.getValue());

        boolean personalizada =
                "Personalizada".equals(cmbTipo.getValue());

        cmbVersion.setDisable(!catalogo);
        cmbEdicion.setDisable(!catalogo);

        txtNombreJugador.setDisable(!personalizada);
        txtNumeroJugador.setDisable(!personalizada);
        txtParches.setDisable(!personalizada);

        if (catalogo) {

            txtNombreJugador.clear();
            txtNumeroJugador.clear();
            txtParches.clear();

        } else if (personalizada) {

            cmbVersion.setValue(null);
            cmbEdicion.setValue(null);
        }
    }

    // Seleccionar y mostrar imagen
    private void seleccionarImagen() {

        FileChooser selector = new FileChooser();

        selector.setTitle("Seleccionar imagen de referencia");

        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Imágenes",
                        "*.png",
                        "*.jpg",
                        "*.jpeg"
                )
        );

        File archivo = selector.showOpenDialog(
                btnSeleccionarImagen.getScene().getWindow()
        );

        if (archivo != null) {

            Image imagen = new Image(archivo.toURI().toString());

            if (imagen.isError()) {
                mostrarAlerta(
                        Alert.AlertType.WARNING,
                        "Imagen no válida",
                        "No se pudo cargar la imagen seleccionada."
                );
                return;
            }

            rutaImagenSeleccionada = archivo.getAbsolutePath();

            lblImagenSeleccionada.setText(archivo.getName());

            imgVistaPrevia.setImage(imagen);
            imgVistaPrevia.setVisible(true);
            imgVistaPrevia.setManaged(true);
        }
    }

    // Guardar o actualizar cotización
    private void guardarOActualizar() {

        try {

            Cliente cliente = cmbCliente.getValue();

            if (cliente == null) {
                throw new IllegalArgumentException(
                        "Debes seleccionar un cliente."
                );
            }

            String tipo = cmbTipo.getValue();

            if (tipo == null) {
                throw new IllegalArgumentException(
                        "Debes seleccionar el tipo de cotización."
                );
            }

            String equipo = txtEquipo.getText().trim();
            String temporada = txtTemporada.getText().trim();
            String talla = cmbTalla.getValue();

            if (equipo.isEmpty() || temporada.isEmpty()) {
                throw new IllegalArgumentException(
                        "Debes completar el equipo y la temporada."
                );
            }

            if (talla == null) {
                throw new IllegalArgumentException(
                        "Debes seleccionar una talla."
                );
            }

            int cantidad = parsearEntero(
                    txtCantidad.getText(),
                    "La cantidad",
                    1
            );

            String rutaImagen = rutaImagenSeleccionada;

            if (modoEdicion) {

                cotizacionEnEdicion.setCliente(cliente);
                cotizacionEnEdicion.setEquipo(equipo);
                cotizacionEnEdicion.setTemporada(temporada);
                cotizacionEnEdicion.setTalla(talla);
                cotizacionEnEdicion.setCantidad(cantidad);
                cotizacionEnEdicion.setRutaImagen(rutaImagen);

                if (cotizacionEnEdicion
                        instanceof CotizacionCatalogo catalogo) {

                    catalogo.setVersion(cmbVersion.getValue());
                    catalogo.setEdicion(cmbEdicion.getValue());

                } else if (cotizacionEnEdicion
                        instanceof CotizacionPersonalizada personalizada) {

                    personalizada.setNombreJugador(
                            txtNombreJugador.getText().trim()
                    );

                    personalizada.setNumeroJugador(
                            parsearEntero(
                                    txtNumeroJugador.getText(),
                                    "El número del jugador",
                                    0
                            )
                    );

                    personalizada.setCantidadParches(
                            parsearEntero(
                                    txtParches.getText(),
                                    "La cantidad de parches",
                                    0
                            )
                    );
                }

                if (cotizacionDAO.actualizar(cotizacionEnEdicion)) {

                    mostrarAlerta(
                            Alert.AlertType.INFORMATION,
                            "Éxito",
                            "La cotización fue actualizada correctamente."
                    );

                    limpiarFormulario();
                    cargarCotizaciones();

                } else {

                    mostrarAlerta(
                            Alert.AlertType.WARNING,
                            "Aviso",
                            "No se encontró la cotización."
                    );

                    cargarCotizaciones();
                }

            } else {

                Cotizacion nuevaCotizacion;

                String codigo = generarCodigo();

                if (tipo.equals("Catálogo")) {

                    String version = cmbVersion.getValue();
                    String edicion = cmbEdicion.getValue();

                    if (version == null || edicion == null) {
                        throw new IllegalArgumentException(
                                "Debes seleccionar la versión y edición."
                        );
                    }

                    nuevaCotizacion = new CotizacionCatalogo(
                            codigo,
                            cliente,
                            equipo,
                            temporada,
                            talla,
                            cantidad,
                            rutaImagen,
                            version,
                            edicion
                    );

                } else {

                    String nombreJugador =
                            txtNombreJugador.getText().trim();

                    if (nombreJugador.isEmpty()) {
                        throw new IllegalArgumentException(
                                "Debes ingresar el nombre del jugador."
                        );
                    }

                    int numeroJugador = parsearEntero(
                            txtNumeroJugador.getText(),
                            "El número del jugador",
                            0
                    );

                    if (numeroJugador > 99) {
                        throw new IllegalArgumentException(
                                "El número del jugador debe estar entre 0 y 99."
                        );
                    }

                    int parches = parsearEntero(
                            txtParches.getText(),
                            "La cantidad de parches",
                            0
                    );

                    nuevaCotizacion = new CotizacionPersonalizada(
                            codigo,
                            cliente,
                            equipo,
                            temporada,
                            talla,
                            cantidad,
                            rutaImagen,
                            nombreJugador,
                            numeroJugador,
                            parches
                    );
                }

                cotizacionDAO.guardar(nuevaCotizacion);

                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Éxito",
                        "La cotización " + codigo
                                + " fue registrada correctamente."
                );

                limpiarFormulario();
                cargarCotizaciones();
            }

        } catch (NumberFormatException e) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Datos incorrectos",
                    "Debes ingresar números válidos en los campos numéricos."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Validación",
                    e.getMessage()
            );

            if (modoEdicion) {
                cargarCotizaciones();
            }

        } catch (SQLException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error de base de datos",
                    "No se pudo guardar la cotización."
            );

            e.printStackTrace();

            if (modoEdicion) {
                cargarCotizaciones();
            }
        }
    }

    // Convertir texto a entero y validar mínimo
    private int parsearEntero(
            String texto,
            String campo,
            int minimo
    ) {

        try {

            int numero = Integer.parseInt(texto.trim());

            if (numero < minimo) {
                throw new IllegalArgumentException(
                        campo + " debe ser como mínimo " + minimo + "."
                );
            }

            return numero;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    campo + " debe ser un número válido."
            );
        }
    }

    // Generar código correlativo COT-001, COT-002...
    private String generarCodigo() {

        int mayor = 0;

        for (Cotizacion cotizacion : listaCotizaciones) {

            String codigo = cotizacion.getCodigo();

            if (codigo != null && codigo.matches("COT-\\d+")) {

                int numero = Integer.parseInt(
                        codigo.substring(4)
                );

                mayor = Math.max(mayor, numero);
            }
        }

        return String.format(
                Locale.ROOT,
                "COT-%03d",
                mayor + 1
        );
    }

    // Preparar edición
    private void prepararEdicion() {

        Cotizacion seleccionada =
                tablaCotizaciones.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            return;
        }

        if (seleccionada.getEstado() == EstadoCotizacion.ENTREGADA) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Aviso",
                    "No se puede editar una cotización entregada."
            );
            return;
        }

        cotizacionEnEdicion = seleccionada;
        modoEdicion = true;

        cmbCliente.setValue(seleccionada.getCliente());

        cmbTipo.setValue(obtenerTipo(seleccionada));
        cmbTipo.setDisable(true);

        txtEquipo.setText(seleccionada.getEquipo());
        txtTemporada.setText(seleccionada.getTemporada());
        cmbTalla.setValue(seleccionada.getTalla());
        txtCantidad.setText(
                String.valueOf(seleccionada.getCantidad())
        );

        if (seleccionada instanceof CotizacionCatalogo catalogo) {

            cmbVersion.setValue(catalogo.getVersion());
            cmbEdicion.setValue(catalogo.getEdicion());

        } else if (seleccionada
                instanceof CotizacionPersonalizada personalizada) {

            txtNombreJugador.setText(
                    personalizada.getNombreJugador()
            );

            txtNumeroJugador.setText(
                    String.valueOf(personalizada.getNumeroJugador())
            );

            txtParches.setText(
                    String.valueOf(personalizada.getCantidadParches())
            );
        }

        rutaImagenSeleccionada = seleccionada.getRutaImagen();

        if (rutaImagenSeleccionada != null
                && !rutaImagenSeleccionada.isBlank()) {

            lblImagenSeleccionada.setText(
                    new File(rutaImagenSeleccionada).getName()
            );

        } else {

            lblImagenSeleccionada.setText(
                    "Ninguna imagen seleccionada"
            );
        }

        btnGuardar.setText("Actualizar cotización");
    }

    // Avanzar estado
    private void avanzarEstado() {

        Cotizacion seleccionada =
                tablaCotizaciones.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            return;
        }

        try {

            seleccionada.avanzarEstado();

            cotizacionDAO.actualizar(seleccionada);

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Estado actualizado",
                    "La cotización avanzó a: "
                            + seleccionada.getEstado().getDescripcion()
            );

            cargarCotizaciones();

        } catch (IllegalStateException e) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Aviso",
                    e.getMessage()
            );

            cargarCotizaciones();

        } catch (SQLException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo actualizar el estado."
            );

            e.printStackTrace();
            cargarCotizaciones();
        }
    }

    // Eliminar cotización
    private void eliminarCotizacion() {

        Cotizacion seleccionada =
                tablaCotizaciones.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar cotización");
        confirmacion.setContentText(
                "¿Estás seguro de eliminar la cotización "
                        + seleccionada.getCodigo() + "?"
        );

        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent()
                && resultado.get() == ButtonType.OK) {

            try {

                cotizacionDAO.eliminar(seleccionada.getCodigo());

                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Éxito",
                        "La cotización fue eliminada."
                );

                cargarCotizaciones();

            } catch (IllegalStateException e) {

                mostrarAlerta(
                        Alert.AlertType.WARNING,
                        "Aviso",
                        e.getMessage()
                );

            } catch (SQLException e) {

                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Error",
                        "No se pudo eliminar la cotización."
                );

                e.printStackTrace();
            }
        }
    }

    // Actualizar botones según selección
    private void actualizarBotonesSeleccion() {

        Cotizacion seleccionada =
                tablaCotizaciones.getSelectionModel().getSelectedItem();

        boolean sinSeleccion = seleccionada == null;

        boolean entregada = !sinSeleccion
                && seleccionada.getEstado() == EstadoCotizacion.ENTREGADA;

        btnEditar.setDisable(sinSeleccion || entregada);
        btnAvanzar.setDisable(sinSeleccion || entregada);
        btnEliminar.setDisable(sinSeleccion || entregada);
    }

    // Limpiar formulario
    private void limpiarFormulario() {

        modoEdicion = false;
        cotizacionEnEdicion = null;

        cmbTipo.setDisable(false);

        cmbCliente.setValue(null);
        cmbTipo.setValue(null);

        txtEquipo.clear();
        txtTemporada.clear();
        cmbTalla.setValue(null);
        txtCantidad.clear();

        txtNombreJugador.clear();
        txtNumeroJugador.clear();
        txtParches.clear();

        cmbVersion.setValue(null);
        cmbEdicion.setValue(null);

        rutaImagenSeleccionada = null;

        lblImagenSeleccionada.setText(
                "Ninguna imagen seleccionada"
        );
        imgVistaPrevia.setImage(null);
        imgVistaPrevia.setVisible(false);
        imgVistaPrevia.setManaged(false);
        btnGuardar.setText("Guardar cotización");

        tablaCotizaciones.getSelectionModel().clearSelection();

        actualizarCamposPorTipo();
    }

    // Obtener tipo de cotización
    private String obtenerTipo(Cotizacion cotizacion) {

        if (cotizacion instanceof CotizacionCatalogo) {
            return "Catálogo";
        }

        if (cotizacion instanceof CotizacionPersonalizada) {
            return "Personalizada";
        }

        return "Desconocido";
    }

    // Formatear valores monetarios
    private String formatearMoneda(int valor) {

        NumberFormat formato =
                NumberFormat.getIntegerInstance(
                        Locale.forLanguageTag("es-CL")
                );

        return "$" + formato.format(valor);
    }

    // Mostrar alertas
    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensaje
    ) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }
}