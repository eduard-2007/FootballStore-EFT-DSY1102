package cl.duoc.footballstore.controller;

import cl.duoc.footballstore.dao.ClienteDAO;
import cl.duoc.footballstore.dao.impl.ClienteDAOImpl;
import cl.duoc.footballstore.model.Cliente;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;

public class ClienteController {

    @FXML private TextField txtBuscar;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;

    @FXML private Label lblErrorNombre;
    @FXML private Label lblErrorCorreo;
    @FXML private Label lblErrorTelefono;
    @FXML private Label lblTotalClientes;

    @FXML private Button btnGuardar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, Number> colId;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colCorreo;
    @FXML private TableColumn<Cliente, String> colTelefono;

    private final ClienteDAO clienteDAO = new ClienteDAOImpl();

    private final ObservableList<Cliente> listaClientes =
            FXCollections.observableArrayList();

    private FilteredList<Cliente> clientesFiltrados;

    private Cliente clienteEnEdicion;
    private boolean modoEdicion = false;

    // Inicialización del controlador
    @FXML
    private void initialize() {

        configurarTabla();

        clientesFiltrados = new FilteredList<>(listaClientes, cliente -> true);
        tablaClientes.setItems(clientesFiltrados);

        txtBuscar.textProperty().addListener(
                (observable, anterior, nuevo) -> aplicarFiltro(nuevo)
        );

        btnGuardar.setOnAction(event -> guardarOActualizar());
        btnLimpiar.setOnAction(event -> limpiarFormulario());
        btnEditar.setOnAction(event -> prepararEdicion());
        btnEliminar.setOnAction(event -> eliminarCliente());

        cargarClientes();
    }

    // Configurar columnas de la tabla
    private void configurarTabla() {
        tablaClientes.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );
        colId.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(dato.getValue().getIdCliente())
        );

        colNombre.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(dato.getValue().getNombre())
        );

        colCorreo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(dato.getValue().getCorreo())
        );

        colTelefono.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(dato.getValue().getTelefono())
        );
    }

    // Cargar clientes desde SQLite
    private void cargarClientes() {

        try {
            listaClientes.setAll(clienteDAO.listar());
            actualizarContador();

        } catch (SQLException e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudieron cargar los clientes."
            );
            e.printStackTrace();
        }
    }

    // Actualizar contador
    private void actualizarContador() {

        int total = listaClientes.size();

        lblTotalClientes.setText(
                total + (total == 1 ? " cliente" : " clientes")
        );
    }

    // Buscar clientes
    private void aplicarFiltro(String criterio) {

        String busqueda = criterio == null
                ? ""
                : criterio.trim().toLowerCase(Locale.ROOT);

        clientesFiltrados.setPredicate(cliente ->

                busqueda.isEmpty()
                        || String.valueOf(cliente.getIdCliente()).contains(busqueda)
                        || cliente.getNombre().toLowerCase(Locale.ROOT).contains(busqueda)
                        || cliente.getCorreo().toLowerCase(Locale.ROOT).contains(busqueda)
                        || (cliente.getTelefono() != null
                        && cliente.getTelefono().toLowerCase(Locale.ROOT).contains(busqueda))
        );
    }

    // Validar formulario
    private boolean validarFormulario() {

        String nombre = txtNombre.getText().trim();
        String correo = txtCorreo.getText().trim();
        String telefono = txtTelefono.getText().trim();

        boolean nombreValido = validarNombre(nombre);
        boolean correoValido = validarCorreo(correo);
        boolean telefonoValido = validarTelefono(telefono);

        lblErrorNombre.setText(
                "Ingresa un nombre válido de entre 2 y 60 caracteres."
        );

        lblErrorCorreo.setText(
                "Ingresa un correo válido, por ejemplo: usuario@duoc.cl."
        );

        lblErrorTelefono.setText(
                "El teléfono debe tener entre 7 y 15 números."
        );

        mostrarError(lblErrorNombre, !nombreValido);
        mostrarError(lblErrorCorreo, !correoValido);
        mostrarError(lblErrorTelefono, !telefonoValido);

        return nombreValido && correoValido && telefonoValido;
    }


    // Validar nombre
    private boolean validarNombre(String nombre) {

        if (nombre.length() < 2 || nombre.length() > 60) {
            return false;
        }

        for (int i = 0; i < nombre.length(); i++) {

            char letra = nombre.charAt(i);

            if (!Character.isLetter(letra)
                    && letra != ' '
                    && letra != '-'
                    && letra != '\'') {
                return false;
            }
        }

        return true;
    }


    // Validar correo
    private boolean validarCorreo(String correo) {

        if (correo.isEmpty() || correo.contains(" ")) {
            return false;
        }

        int arroba = correo.indexOf('@');

        if (arroba <= 0 || arroba != correo.lastIndexOf('@')) {
            return false;
        }

        int punto = correo.lastIndexOf('.');

        if (punto <= arroba + 1 || punto >= correo.length() - 2) {
            return false;
        }

        if (correo.contains("..")) {
            return false;
        }

        return true;
    }


    // Validar teléfono
    private boolean validarTelefono(String telefono) {

        if (telefono.isEmpty()) {
            return true;
        }

        int cantidadNumeros = 0;
        boolean parentesisAbierto = false;

        for (int i = 0; i < telefono.length(); i++) {

            char caracter = telefono.charAt(i);

            if (Character.isDigit(caracter)) {
                cantidadNumeros++;
            }
            else if (caracter == '+' && i == 0) {
                continue;
            }
            else if (caracter == ' ' || caracter == '-' || caracter == '.') {
                continue;
            }
            else if (caracter == '(' && !parentesisAbierto) {
                parentesisAbierto = true;
            }
            else if (caracter == ')' && parentesisAbierto) {
                parentesisAbierto = false;
            }
            else {
                return false;
            }
        }

        return !parentesisAbierto
                && cantidadNumeros >= 7
                && cantidadNumeros <= 15;
    }

    // Mostrar u ocultar mensajes de error
    private void mostrarError(Label etiqueta, boolean mostrar) {

        etiqueta.setVisible(mostrar);
        etiqueta.setManaged(mostrar);
    }


    // Guardar o actualizar cliente
    private void guardarOActualizar() {

        if (!validarFormulario()) {
            return;
        }

        String nombre = txtNombre.getText().trim();
        String correo = txtCorreo.getText().trim();
        String telefono = txtTelefono.getText().trim();

        try {

            if (modoEdicion && clienteEnEdicion != null) {

                Cliente actualizado = new Cliente(
                        clienteEnEdicion.getIdCliente(),
                        nombre,
                        correo,
                        telefono.isEmpty() ? null : telefono
                );

                boolean resultado = clienteDAO.actualizar(actualizado);

                if (resultado) {
                    mostrarAlerta(
                            Alert.AlertType.INFORMATION,
                            "Actualización exitosa",
                            "El cliente fue actualizado correctamente."
                    );
                }

            } else {

                Cliente nuevo = new Cliente(
                        0,
                        nombre,
                        correo,
                        telefono.isEmpty() ? null : telefono
                );

                clienteDAO.guardar(nuevo);

                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Registro exitoso",
                        "El cliente fue registrado correctamente."
                );
            }

            limpiarFormulario();
            cargarClientes();

        } catch (SQLException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error de base de datos",
                    "No se pudo guardar el cliente."
            );

            e.printStackTrace();
        }
    }

    // Preparar edición
    private void prepararEdicion() {

        Cliente seleccionado =
                tablaClientes.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Selecciona un cliente",
                    "Debes seleccionar un cliente para editar."
            );
            return;
        }

        clienteEnEdicion = seleccionado;
        modoEdicion = true;

        txtNombre.setText(seleccionado.getNombre());
        txtCorreo.setText(seleccionado.getCorreo());
        txtTelefono.setText(seleccionado.getTelefono());

        btnGuardar.setText("Actualizar cliente");
    }

    // Eliminar cliente
    private void eliminarCliente() {

        Cliente seleccionado =
                tablaClientes.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Selecciona un cliente",
                    "Debes seleccionar un cliente para eliminar."
            );
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar a " + seleccionado.getNombre() + "?");
        confirmacion.setContentText(
                "Esta acción no se puede deshacer."
        );

        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {

            try {

                boolean eliminado =
                        clienteDAO.eliminar(seleccionado.getIdCliente());

                if (eliminado) {

                    mostrarAlerta(
                            Alert.AlertType.INFORMATION,
                            "Eliminación exitosa",
                            "El cliente fue eliminado correctamente."
                    );

                    limpiarFormulario();
                    cargarClientes();
                }

            } catch (SQLException e) {

                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "No se puede eliminar",
                        "Este cliente podría tener cotizaciones asociadas."
                );

                e.printStackTrace();
            }
        }
    }

    // Limpiar formulario
    private void limpiarFormulario() {

        txtNombre.clear();
        txtCorreo.clear();
        txtTelefono.clear();

        mostrarError(lblErrorNombre, false);
        mostrarError(lblErrorCorreo, false);
        mostrarError(lblErrorTelefono, false);

        modoEdicion = false;
        clienteEnEdicion = null;

        btnGuardar.setText("Guardar cliente");

        tablaClientes.getSelectionModel().clearSelection();
    }

    // Mostrar mensajes
    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensaje) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }
}