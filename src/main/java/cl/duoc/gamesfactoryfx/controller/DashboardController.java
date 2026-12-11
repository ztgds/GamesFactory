package cl.duoc.gamesfactoryfx.controller;

import cl.duoc.gamesfactoryfx.dao.clientes.ClienteDao;
import cl.duoc.gamesfactoryfx.dao.clientes.ClienteDaoMySql;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

// El controller de la pantalla principal
// (botones, tabla de clientes)
public class DashboardController {
    // Los @FXML son los campos que JavaFX "llena" al cargar el archivo FXML,
    // los conecta por nombre. No se inicializan aqui, JavaFX lo hace solo.
    @FXML
    private TextField direccionField;

    @FXML
    private TableColumn<Cliente, String> colDireccion;

    @FXML
    private TableColumn<Cliente, String> colCorreo;

    @FXML
    private TableColumn<Cliente, Integer> colId;

    @FXML
    private TableColumn<Cliente, String> colNombre;

    @FXML
    private TextField correoField;

    @FXML
    private Button agregarClienteButton;

    @FXML
    private Button eliminarClienteButton;

    @FXML
    private TextField idField;

    @FXML
    private Button modificarClienteButton;

    @FXML
    private TextField nombreField;

    @FXML
    private TableView<Cliente> tablaClientes;

    // El DAO que va a la base a buscar/guardar clientes, y la lista que alimenta la tabla
    private final ClienteDao CLIENTE_DAO = new ClienteDaoMySql();
    private final ObservableList<Cliente> DATOS = FXCollections.observableArrayList();

    // JavaFX llama a esto solo una vez, justo despues de cargar el FXML
    @FXML
    public void initialize() {

        // Le dice a cada columna de la tabla donde sacar su valor
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        tablaClientes.setItems(DATOS);

        // Que el ID solo deje escribir numeros
        restringirFieldIntegerPos(idField);

        // Si escribes un ID, te selecciona ese cliente, si lo limpias, limpia el formulario
        idField.textProperty().addListener((obs, oldv, newv) -> {
            if (newv != null && !newv.isEmpty()) {
                // Selecciona un Cliente en base al ID ingresado
                seleccionarCliente(Integer.parseInt(newv));
            }
            else {
                // Limpia el formulario cuando el usuario limpia el campo de ID
                limpiarFormulario();
            }
        });

        // Si se selecciona un cliente en la tabla, lo carga en el formulario
        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, olds, news) -> {
            if (news != null) {
                seleccionarCliente(null);
            }
        });

        // Si se selecciona una fila vacia (fuera de cualquier cliente), borra la seleccion
        tablaClientes.setRowFactory(tv -> {
            TableRow<Cliente> fila = new TableRow<>();
            fila.setOnMouseClicked(event -> {
                if (fila.isEmpty()) {
                    limpiarFormulario();
                }
            });
            return fila;
        });

        // Arranca cargando los clientes que hay y deja el formulario limpio
        cargarClientes();
        limpiarFormulario();
    }

    // Carga los clientes desde la base de datos y los deja listos para la tabla
    private void cargarClientes() {
        try {
            List<Cliente> clientes = CLIENTE_DAO.listarTodos();
            if (clientes != null) {
                DATOS.setAll(clientes);
            }
        }
        catch (Exception e) {
            // Si la base de datos devuelve algo raro o no se pudo conectar
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar la base de DATOS: ", (e+"\n"+"\n Por favor, comuniquese con el administrador"));
        }

    }

    // Agrega un cliente nuevo
    @FXML
    private void guardarCliente() {
        Cliente cliente = null;

        try {
            cliente = new Cliente (
                    null,
                    "00000000-0",
                    nombreField.getText().trim(),
                    correoField.getText().trim(),
                    direccionField.getText().trim()
            );

            CLIENTE_DAO.insertar(cliente);
            // Si no se pudo conectar, avisa y se queda ahi
            if (!CLIENTE_DAO.getConectado()) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
                return;
            }

            cargarClientes();
            limpiarFormulario();
        }
        catch (IllegalArgumentException e) {
            // nombre vacio, correo mal, etc
            mostrarAlerta(Alert.AlertType.WARNING, "No se pudo agregar Cliente", e.getMessage());
        }
    }

    // Actualiza el cliente con cualquier dato modificado
    @FXML
    private void actualizarCliente() {
        // Revisa si hay un cliente seleccionado en la tabla
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();

        // Si no hay nada seleccionado, intenta obtenerlo por el campo de ID
        if (seleccionado == null) {
            seleccionado = DATOS.get(Integer.parseInt(idField.getText()));
        }

        // Si no hay ningun cliente no actualiza
        if (seleccionado == null) {
            return;
        }

        final Integer ID = seleccionado.getId();

        Cliente cliente = null;

        try {
            cliente = new Cliente (
                    ID,
                    "00000000-0",
                    nombreField.getText().trim(),
                    correoField.getText().trim(),
                    direccionField.getText().trim()
            );

            CLIENTE_DAO.actualizar(cliente);
            if (!CLIENTE_DAO.getConectado()) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
                return;
            }

            cargarClientes();
            limpiarFormulario();
        }
        catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Error al actualizar Cliente", e.getMessage());
        }
    }

    /**
     * Elimina a un cliente en base a su ID o a la seleccion.
     */
    @FXML
    private void eliminarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            final Integer ID = Integer.parseInt(idField.getText());
            seleccionado = DATOS.get(ID);
        }

        if (seleccionado == null) {
            return;
        }

        CLIENTE_DAO.eliminar(seleccionado.getId());
        if (!CLIENTE_DAO.getConectado()) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
            return;
        }

        cargarClientes();
        limpiarFormulario();
    }

    /**
     * Limpia selecciones e input del usuario.
     */
    private void limpiarFormulario() {
        nombreField.clear();
        correoField.clear();
        direccionField.clear();

        tablaClientes.getSelectionModel().clearSelection();

        agregarClienteButton.setDisable(false);
        modificarClienteButton.setDisable(true);
        eliminarClienteButton.setDisable(true);

        idField.clear();
    }

    /**
     * Selecciona a un cliente en base a un ID, o la seleccion de la tabla.
     */
    void seleccionarCliente(Integer id) {
        Cliente seleccionado = null;

        if (id == null) {
            seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        }
        else if (id > 0) {
            seleccionado = CLIENTE_DAO.buscarPorId(id);
        }

        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cliente no encontrado", "El Cliente ingresado no existe en la base de DATOS.");
            return;
        }

        // Lo carga en la tabla y en los campos del formulario
        tablaClientes.getSelectionModel().select(seleccionado);

        idField.setText(String.valueOf(seleccionado.getId()));
        nombreField.setText(seleccionado.getNombre());
        correoField.setText(seleccionado.getCorreo());
        direccionField.setText(seleccionado.getDireccion());

        // Ya hay un cliente elegido, ahora se puede modificar y borrar
        agregarClienteButton.setDisable(true);
        modificarClienteButton.setDisable(false);
        eliminarClienteButton.setDisable(false);
    }

    /**
     * Muestra una alerta en pantalla.
     */
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        // Espera a que el usuario la cierre antes de seguir
        alerta.showAndWait();
    }

    /**
     * Restringe un TextField para que solo permita valores numericos Integer positivos.
     */
    private void restringirFieldIntegerPos(TextField field) {
        field.setTextFormatter(new TextFormatter<>(change ->
            change.getControlNewText().matches("^(0|[1-9]\\d*)?$") ? change : null
        ));
    }

    // metodos de los botones del dashView;
    @FXML
    void onAgregarCliente(ActionEvent event) {
        guardarCliente();
    }

    @FXML
    void onEliminarCliente(ActionEvent event) {
        eliminarCliente();
    }

    @FXML
    void onModificarCliente(ActionEvent event) {
        actualizarCliente();
    }
}
