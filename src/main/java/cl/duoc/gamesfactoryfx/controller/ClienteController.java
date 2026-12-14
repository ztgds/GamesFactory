package cl.duoc.gamesfactoryfx.controller;

import cl.duoc.gamesfactoryfx.common.Utilidades;
import cl.duoc.gamesfactoryfx.dao.clientes.ClienteDao;
import cl.duoc.gamesfactoryfx.dao.clientes.ClienteDaoMySql;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;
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

    /**
     * Columnas de la tabla cliente
     */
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

    /**
     * Campos de texto del formulario y buscador por ID
     */

    @FXML
    private TextField direccionField;

    @FXML
    private TextField correoField;

    @FXML
    private TextField rutField;

    @FXML
    private TextField telefonoField;

    @FXML
    private TextField idField;

    @FXML
    private TextField nombreField;

    /**
     * Botones de accion de la interfaz
     */
    @FXML
    private Button agregarClienteButton;

    @FXML
    private Button eliminarClienteButton;

    @FXML
    private Button modificarClienteButton;

    /**
     * Tabla donde se muestran los clientes
     */
    @FXML
    private TableView<Cliente> tablaClientes;

    /**
     * Guarda la ventana para poder cerrarla despues
     */
    private Stage ventana;

    /**
     * Un objeto que guarda, busca, edita y borra en la base de datos
     */
    private final ClienteDao clienteDao = new ClienteDaoMySql();

    /**
     * Lista que carga a los clientes en la tabla
     */
    private final ObservableList<Cliente> datos = FXCollections.observableArrayList();

    /**
     * Guarda el cliente que se esta editando
     */
    private Cliente clienteEnEdicion;

    /**
     * Metodo que se ejecuta automaticamente para configurar la tabla y sus eventos
     */
    @FXML
    public void initialize()
    {
        /**
         * Si no tiene tabla no hace nada
         */
        if (tablaClientes == null)
        {
            return;
        }

        /**
         * Conecta cada columna de la tabla con los datos del cliente
         */
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        tablaClientes.setItems(datos);

        /**
         * Que solo se pueda escribir numeros positivos en el campo ID
         */
        Utilidades.restringirFieldIntegerPos(idField);

        /**
         * Actualiza la seleccion en base al ID o Limpia la seleccion si el texto esta vacio
         */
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

        /**
         * Actualiza la seleccion en base al elemento seleccionado en la tabla
         */
        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, olds, news) -> {
            if (news != null) {
                seleccionarCliente(null);
            }
        });

        /**
         * Quita la seleccion al item actual al hacer click en un espacio vacio de la tabla
         */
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

        // Carga los clientes iniciales y limpia el formulario
        cargarClientes();
        limpiarFormulario();
    }

    /**
     * Metodo que trae todos los clientes de la base de datos y los muestra en la tabla
     */
    private void cargarClientes() {
        try {

            List<Cliente> clientes = clienteDao.listarTodos();
            if (clientes != null) {

                datos.setAll(clientes);
            }
        }
        catch (Exception e) {

            // Si un valor en la base de datos es incorrecto
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar la base de datos: ", (e+"\n"+"\n Por favor, comuniquese con el administrador"));
        }

    }

    /**
     * Metodo que permite guardar un cliente nuevo y guardarlo en la base de datos
     */
    @FXML
    private void guardarCliente()
    {
        Cliente cliente = null;

        try {

            // Objeto Cliente que toma lo escrito en los campos de texto
            cliente = new Cliente (
                    // El ID es asignado automaticamente por la base de datos
                    null,
                    rutField.getText().trim(),
                    nombreField.getText().trim(),
                    correoField.getText().trim(),
                    Integer.parseInt(telefonoField.getText().trim()),
                    direccionField.getText().trim()
            );

            // Guarda el cliente y verifica si hubo conexion con la base de datos
            clienteDao.insertar(cliente);
            if (!clienteDao.getConectado()) {

                Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
                return;
            }

            cargarClientes();
            limpiarFormulario();

            // Cierra la ventana del formulario si esta abierta
            if (ventana != null) {
                ventana.close();
            }
        }
        catch (IllegalArgumentException e) {

            // Muestra una alerta si algun dato ingresado no es valido
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "No se pudo agregar Cliente", e.getMessage());
        }
    }

    /**
     * Metodo que guarda los cambios realizados a un cliente
     */
    @FXML
    private void actualizarCliente()
    {
        // Se queda el mismo ID del cliente que se esta editando
        final Integer ID = clienteEnEdicion.getId();

        Cliente cliente = null;

        try {

            cliente = new Cliente (
                    ID,
                    rutField.getText().trim(),
                    nombreField.getText().trim(),
                    correoField.getText().trim(),
                    Integer.parseInt(telefonoField.getText().trim()),
                    direccionField.getText().trim()
            );

            // Actualiza el registro en la base de datos y comprueba la conexion
            clienteDao.actualizar(cliente);
            if (!clienteDao.getConectado()) {

                Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
                return;
            }

            cargarClientes();
            limpiarFormulario();

            // Cierra la ventana al terminar
            if (ventana != null) {
                ventana.close();
            }
        }
        catch (IllegalArgumentException e) {

            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Error al actualizar Cliente", e.getMessage());
        }
    }

    /**
     * Elimina a un cliente en base a su ID o a la seleccion
     */
    @FXML
    private void eliminarCliente() {

        // Busca el cliente seleccionado en la tabla
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();

        // Si no hay nada seleccionado intenta buscarlo por ID
        if (seleccionado == null) {

            final Integer id = Integer.parseInt(idField.getText());
            seleccionado = datos.get(id);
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
     * Limpia selecciones e input del usuario (Borra el ID buscado y desactiva los botones de eliminar/modificar)
     */
    private void limpiarFormulario() {

        // La instancia es parte de la ventana del formulario y no contiene los items a limpiar.
        if (tablaClientes == null) {
            return;
        }

        tablaClientes.getSelectionModel().clearSelection();

        modificarClienteButton.setDisable(true);
        eliminarClienteButton.setDisable(true);

        idField.clear();
    }

    /**
     * Selecciona a un cliente en base a un ID, o la seleccion de la tabla
     */
    void seleccionarCliente(Integer id) {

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

        /*rutField.setText(String.valueOf(seleccionado.getRut()));
        nombreField.setText(seleccionado.getNombre());
        correoField.setText(seleccionado.getCorreo());
        telefonoField.setText(String.valueOf(seleccionado.getTelefono()));
        direccionField.setText(seleccionado.getDireccion());
        agregarClienteButton.setDisable(true);*/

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
    private void cargarFormulario(Cliente cliente) {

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
}