package cl.duoc.gamesfactoryfx.controller;

import cl.duoc.gamesfactoryfx.common.Utilidades;
import cl.duoc.gamesfactoryfx.dao.VistaException;
import cl.duoc.gamesfactoryfx.dao.clientes.ClienteDaoMySql;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;
import cl.duoc.gamesfactoryfx.repository.ClienteRepository;
import cl.duoc.gamesfactoryfx.repository.MySqlClienteRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;

public class ClienteController {

    /**
     * Ruta de la vista actual.
     */
    private static final String RUTA = "/cl/duoc/gamesfactoryfx/view/cliente/";

    @FXML
    private TextField direccionField;

    @FXML
    private TableColumn<Cliente, Integer> colTelefono;

    @FXML
    private TableColumn<Cliente, String> colRut;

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
    private TextField rutField;

    @FXML
    private TextField telefonoField;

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
    private Label errorLabel;

    @FXML
    private TableView<Cliente> tablaClientes;

    private Stage ventana;

    // El controlador consume SOLO el Repository (capa que centraliza el
    // acceso a datos). La implementacion concreta del DAO se inyecta aqui,
    // de modo que la logica no depende de como se guardan los datos.
    private final ClienteRepository clienteDao = new MySqlClienteRepository(new ClienteDaoMySql());
    private final ObservableList<Cliente> DATOS = FXCollections.observableArrayList();

    private Cliente clienteEnEdicion;

    private Cliente clienteSample;

    @FXML
    public void initialize() throws VistaException {
        if (errorLabel != null)
        {
            iniciarFormulario();
        }

        if (tablaClientes != null)
        {
           iniciarVista();
        }
    }

    private void iniciarFormulario()
    {
        errorLabel.setText("");
        inicializarValidacion();
    }

    private void iniciarVista() throws VistaException
    {
        if (!clienteDao.getConectado())
        {
            throw new VistaException("Error al cargar la vista, retornando al menu principal.");
        }

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        tablaClientes.setItems(DATOS);

        Utilidades.restringirFieldIntegerPos(idField);

        // Actualiza la seleccion en base al ID o Limpia la seleccion si el texto esta vacio.
        idField.textProperty().addListener((obs, oldv, newv) -> {
            if (newv != null && !newv.isEmpty())
            {
                // Selecciona un Cliente en base al ID ingresado
                seleccionarCliente(Integer.parseInt(newv));
            }
            else
            {
                // Limpia el formulario cuando el usuario limpia el campo de ID
                limpiarFormulario();
            }
        });

        // Actualiza la seleccion en base a el elemento seleccionado por el usuario.
        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, olds, news) -> {
            if (news != null) {
                seleccionarCliente(null);
            }
        });

        // Quita la seleccion al item actual al hacer click fuera de este en la tabla.
        tablaClientes.setRowFactory(tv -> {
            TableRow<Cliente> fila = new TableRow<>();
            fila.setOnMouseClicked(event -> {
                if (fila.isEmpty())
                {
                    limpiarFormulario();
                }
            });
            return fila;
        });

        cargarClientes();
        limpiarFormulario();
    }

    private void cargarClientes()
    {
        try
        {
            List<Cliente> clientes = clienteDao.listarTodos();
            if (clientes != null)
            {
                DATOS.setAll(clientes);
            }
        }
        catch (Exception e)
        {
            // Si un valor en la base de datos es incorrecto
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar la base de datos: ", (e+"\n"+"\n Por favor, comuniquese con el administrador"));
        }
    }

    @FXML
    private void guardarCliente()
    {
        Cliente cliente = null;

        try
        {
            cliente = new Cliente (
                    // El ID es asignado AUTOMATICAMENTE por la base de datos
                    null,
                    rutField.getText().trim(),
                    nombreField.getText().trim(),
                    correoField.getText().trim(),
                    Integer.parseInt(telefonoField.getText().trim()),
                    direccionField.getText().trim()
            );

            clienteDao.insertar(cliente);
            if (!clienteDao.getConectado())
            {
                Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
                return;
            }

            cargarClientes();
            limpiarFormulario();

            if (ventana != null) {
                ventana.close();
            }
        }
        catch (IllegalArgumentException e)
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "No se pudo agregar Cliente", e.getMessage());
        }
    }

    @FXML
    private void actualizarCliente()
    {
        final Integer ID = clienteEnEdicion.getId();

        Cliente cliente = null;

        try
        {
            cliente = new Cliente (
                    ID,
                    rutField.getText().trim(),
                    nombreField.getText().trim(),
                    correoField.getText().trim(),
                    Integer.parseInt(telefonoField.getText().trim()),
                    direccionField.getText().trim()
            );

            clienteDao.actualizar(cliente);
            if (!clienteDao.getConectado())
            {
                Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
                return;
            }

            cargarClientes();
            limpiarFormulario();

            if (ventana != null) {
                ventana.close();
            }
        }
        catch (IllegalArgumentException e)
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Error al actualizar Cliente", e.getMessage());
        }
    }

    /**
     * Elimina a un cliente en base a su ID o a la seleccion.
     */
    @FXML
    private void eliminarCliente() {

        // Busca el cliente seleccionado en la tabla
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();

        // Si no hay nada seleccionado intenta buscarlo por ID
        if (seleccionado == null) {

            final Integer id = Integer.parseInt(idField.getText());
            seleccionado = DATOS.get(id);
        }

        if (seleccionado == null) {

            return;
        }

        // Borra el cliente de la base de datos y actualiza la tabla
        clienteDao.eliminar(seleccionado.getId());
        if (!clienteDao.getConectado())
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
            return;
        }

        cargarClientes();
        limpiarFormulario();
    }

    /**
     * Limpia selecciones e input del usuario.
     */
    private void limpiarFormulario()
    {
        // La instancia es parte de la ventana del formulario y no contiene los items a limpiar.
        if (tablaClientes == null)
        {
            return;
        }

        tablaClientes.getSelectionModel().clearSelection();

        modificarClienteButton.setDisable(true);
        eliminarClienteButton.setDisable(true);

        idField.clear();
    }

    /**
     * Selecciona a un cliente en base a un ID, o la seleccion de la tabla.
     */
    void seleccionarCliente(Integer id)
    {
        Cliente seleccionado = null;

        // Toma la fila seleccionada si viene de la tabla, si viene del ID lo busca en la base de datos
        if (id == null) {

            seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        }
        else if (id > 0) {

            seleccionado = clienteDao.buscarPorId(id);
        }

        // Si no se encontro a un cliente con ambos metodos, el cliente no existe.
        if (seleccionado == null) {

            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Cliente no encontrado", "El Cliente ingresado no existe en la base de datos.");
            return;
        }

        // Marca el cliente en la tabla, muestra su ID y activa los botones de accion
        tablaClientes.getSelectionModel().select(seleccionado);

        idField.setText(String.valueOf(seleccionado.getId()));

        modificarClienteButton.setDisable(false);
        eliminarClienteButton.setDisable(false);
    }

    /**
     * Boton para guardar dentro del formulario (si guarda o actualiza)
     */
    @FXML
    void onAgregarCliente(ActionEvent event) {
        if (clienteEnEdicion == null) {

            guardarCliente();
        }
        else {

            actualizarCliente();
        }
    }


    /**
     * Boton para eliminar cliente
     */
    @FXML
    void onEliminarCliente(ActionEvent event) {
        eliminarCliente();
    }

    /**
     * Boton para modificar cliente
     */
    @FXML
    void onModificarCliente(ActionEvent event) {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {

            abrirFormulario(seleccionado);
        }
    }

    /**
     * Boton para agregar nuevo cliente
     */
    @FXML
    void onAgregarNuevoCliente(ActionEvent event) {
        abrirFormulario(null);
    }

    /**
     * Abre la ventana del formulario.
     * @param cliente permite cargar un cliente para permitir la modificacion.
     */
    private void abrirFormulario(Cliente cliente) {

        try {

            // Carga la vista del formulario
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA + "agregarClienteView.fxml"));
            Parent root = loader.load();

            ClienteController formulario = loader.getController();

            // Si se paso un cliente rellena el formulario
            if (cliente != null) {

                formulario.cargarFormulario(cliente);
            }

            // Configura y muestra la ventana bloqueando la de atras
            Stage ventana = new Stage();
            formulario.ventana = ventana;

            ventana.setTitle(cliente == null ? "Agregar Cliente" : "Modificar Cliente");
            ventana.setScene(new Scene(root));
            ventana.initOwner(tablaClientes.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.showAndWait();

            // Al cerrar el formulario actualiza la tabla con los cambios
            cargarClientes();
        }
        catch (IOException e) {

            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir el formulario", e.getMessage());
        }
    }

    /**
     * Rellena el formulario con los datos del cliente a modificar.
     */
    private void cargarFormulario(Cliente cliente)
    {
        clienteEnEdicion = cliente;

        // Bloquea el rut para que no se pueda cambiar al editar
        if (cliente != null) {
            rutField.setDisable(true);
        }

        rutField.setText(cliente.getRut());
        nombreField.setText(cliente.getNombre());
        correoField.setText(cliente.getCorreo());
        telefonoField.setText(String.valueOf(cliente.getTelefono()));
        direccionField.setText(cliente.getDireccion());

        agregarClienteButton.setText("Modificar Cliente");
    }

    /**
     * Cierra la ventana del formulario
     */
    private void cerrarFormulario() {
        ventana.close();
    }

    /**
     * Comprueba la validez de campos en tiempo real utilizando una instancia del objeto para comprobacion.
     */
    private void inicializarValidacion()
    {
        clienteSample = new Cliente();
        errorLabel.setText("");

        Utilidades.validarCampo(rutField, errorLabel, t -> clienteSample.setRut(t));
        Utilidades.validarCampo(nombreField, errorLabel, t -> clienteSample.setNombre(t));
        Utilidades.validarCampo(correoField, errorLabel, t -> clienteSample.setCorreo(t));
        Utilidades.validarCampo(telefonoField, errorLabel, t -> clienteSample.setTelefono(Integer.valueOf(t)));
        Utilidades.validarCampo(direccionField, errorLabel, t -> clienteSample.setDireccion(t));

    }
}