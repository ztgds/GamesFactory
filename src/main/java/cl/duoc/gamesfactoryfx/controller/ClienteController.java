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

public class ClienteController { // el controlador de la vista de clientes

    /**
     * Ruta de la vista actual.
     */
    private static final String RUTA = "/cl/duoc/gamesfactoryfx/view/cliente/"; // donde viven las vistas de cliente

    @FXML
    private TextField direccionField; // el campo de la direccion

    @FXML
    private TableColumn<Cliente, Integer> colTelefono; // la columna del telefono

    @FXML
    private TableColumn<Cliente, String> colRut; // la columna del rut

    @FXML
    private TableColumn<Cliente, String> colDireccion; // la columna de la direccion

    @FXML
    private TableColumn<Cliente, String> colCorreo; // la columna del correo

    @FXML
    private TableColumn<Cliente, Integer> colId; // la columna del id

    @FXML
    private TableColumn<Cliente, String> colNombre; // la columna del nombre

    @FXML
    private TextField correoField; // el campo del correo

    @FXML
    private TextField rutField; // el campo del rut

    @FXML
    private TextField telefonoField; // el campo del telefono

    @FXML
    private Button agregarClienteButton; // el boton que guarda

    @FXML
    private Button eliminarClienteButton; // el boton que borra

    @FXML
    private TextField idField; // el campo para buscar por id

    @FXML
    private Button modificarClienteButton; // el boton que modifica

    @FXML
    private TextField nombreField; // el campo del nombre

    @FXML
    private Label errorLabel; // el label de los avisos

    @FXML
    private TableView<Cliente> tablaClientes; // la tabla con los clientes

    private Stage ventana; // la ventana del formulario

    // El controlador consume SOLO el Repository (capa que centraliza el
    // acceso a datos). La implementacion concreta del DAO se inyecta aqui,
    // de modo que la logica no depende de como se guardan los datos.

    private final ClienteRepository clienteDao = new MySqlClienteRepository(new ClienteDaoMySql()); // el acceso a los clientes por la base de datos
    private final ObservableList<Cliente> DATOS = FXCollections.observableArrayList(); // la lista observable

    private Cliente clienteEnEdicion; // el cliente que se esta editando

    private Cliente clienteSample; // un cliente de prueba para validar

    @FXML
    public void initialize() throws VistaException { // inicia la vista
        if (errorLabel != null) // si existe el label de avisos
        {
            iniciarFormulario(); // arranca el formulario
        }

        if (tablaClientes != null) // si existe la tabla
        {
           iniciarVista(); // arranca la vista completa
        }
    }

    private void iniciarFormulario() // deja el formulario limpio al inicio
    {
        errorLabel.setText(""); // borra el aviso anterior
        inicializarValidacion(); // arma la validacion de los campos
    }

    private void iniciarVista() throws VistaException // prepara toda la vista
    {
        if (!clienteDao.getConectado()) // si no hay conexion a la base de datos
        {
            throw new VistaException("Error al cargar la vista, retornando al menu principal."); // no se puede seguir y vuelve al menu
        }

        colId.setCellValueFactory(new PropertyValueFactory<>("id")); // le dice a la columna de donde sacar el id
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut")); // de donde sacar el rut
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre")); // de donde sacar el nombre
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo")); // de donde sacar el correo
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono")); // de donde sacar el telefono
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion")); // de donde sacar la direccion
        tablaClientes.setItems(DATOS); // le pasa la lista a la tabla

        Utilidades.restringirFieldIntegerPos(idField); // solo deja numeros en el campo del id

        // Actualiza la seleccion en base al ID o Limpia la seleccion si el texto esta vacio.
        idField.textProperty().addListener((obs, oldv, newv) -> { // revisa cuando cambia el id
            if (newv != null && !newv.isEmpty()) // si escribio algo
            {
                // Selecciona un Cliente en base al ID ingresado
                seleccionarCliente(Integer.parseInt(newv)); // lo busca por ese id
            }
            else // si lo dejo vacio
            {
                // Limpia el formulario cuando el usuario limpia el campo de ID
                limpiarFormulario(); // lo deja limpio
            }
        });

        // Actualiza la seleccion en base a el elemento seleccionado por el usuario.
        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, olds, news) -> { // revisa cuando elige una fila
            if (news != null) { // si eligio una
                seleccionarCliente(null); // lo busca por la fila
            }
        });

        // Quita la seleccion al item actual al hacer click fuera de este en la tabla.
        tablaClientes.setRowFactory(tv -> { // se arma cada fila
            TableRow<Cliente> fila = new TableRow<>(); // la fila nueva
            fila.setOnMouseClicked(event -> { // revisa el click en la fila
                if (fila.isEmpty()) // si el click fue fuera de las filas
                {
                    limpiarFormulario(); // borra lo que tenia
                }
            });
            return fila; // la fila lista para la tabla
        });

        cargarClientes(); // llena la tabla
        limpiarFormulario(); // deja el formulario limpio
    }

    private void cargarClientes() // trae todos los clientes
    {
        try
        {
            List<Cliente> clientes = clienteDao.listarTodos(); // saca la lista completa
            if (clientes != null) // si salio algo
            {
                DATOS.setAll(clientes); // rellena la lista
            }
        }
        catch (Exception e) // si la base no responde bien
        {
            // Si un valor en la base de datos es incorrecto
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar la base de datos: ", (e+"\n"+"\n Por favor, comuniquese con el administrador"));
        }
    }

    @FXML
    private void guardarCliente() // guarda un cliente nuevo
    {
        Cliente cliente = null; // el cliente que se va a guardar

        try
        {
            cliente = new Cliente ( // arma el cliente
                    // El ID es asignado AUTOMATICAMENTE por la base de datos
                    null, // sin id, la base lo pone
                    rutField.getText().trim(), // lo que se escribio en el rut
                    nombreField.getText().trim(), // lo del nombre
                    correoField.getText().trim(), // lo del correo
                    Integer.parseInt(telefonoField.getText().trim()), // el telefono, en numero
                    direccionField.getText().trim() // la direccion
            );

            clienteDao.insertar(cliente); // lo guarda en la base
            if (!clienteDao.getConectado()) // si la base no conecta
            {
                // Alerta de error
                Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
                return;
            }

            cargarClientes();
            limpiarFormulario();

            if (ventana != null) { // si hay ventana abierta
                ventana.close(); // la cierro
            }
        }
        catch (IllegalArgumentException e) // si un campo no fue valido
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "No se pudo agregar Cliente", e.getMessage()); // aviso al usuario
        }
    }

    @FXML
    private void actualizarCliente() // guarda los cambios de uno existente
    {
        final Integer ID = clienteEnEdicion.getId(); // el id del que se edita

        Cliente cliente = null; // el cliente con los cambios

        try
        {
            cliente = new Cliente ( // arma el cliente
                    ID, // el id que ya tenia
                    rutField.getText().trim(), // lo del rut
                    nombreField.getText().trim(), // lo del nombre
                    correoField.getText().trim(), // lo del correo
                    Integer.parseInt(telefonoField.getText().trim()), // el telefono, en numero
                    direccionField.getText().trim() // la direccion
            );

            clienteDao.actualizar(cliente); // lo actualiza en la base de datos
            if (!clienteDao.getConectado()) // si la base no conecta
            {
                // Alerta de error
                Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
                return;
            }

            cargarClientes();
            limpiarFormulario();

            if (ventana != null) { // si hay ventana abierta
                ventana.close(); // se cierra
            }
        }
        catch (IllegalArgumentException e) // si un campo no fue valido
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Error al actualizar Cliente", e.getMessage()); // aviso al usuario
        }
    }

    /**
     * Elimina a un cliente en base a su ID o a la seleccion.
     */
    @FXML
    private void eliminarCliente() { // borra un cliente

        // Busca el cliente seleccionado en la tabla
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem(); // el que tiene marcado en la tabla

        // Si no hay nada seleccionado intenta buscarlo por ID
        if (seleccionado == null) { // si no marco nada

            final Integer id = Integer.parseInt(idField.getText()); // el id del campo
            seleccionado = DATOS.get(id); // lo busca en la lista
        }

        if (seleccionado == null) { // si al final no hay nadie

            return; // no se borra nada
        }

        // Borra el cliente de la base de datos y actualiza la tabla
        clienteDao.eliminar(seleccionado.getId()); // lo borra de la base
        if (!clienteDao.getConectado()) // si la base no conecta
        {
            // Alerta de error
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
            return;
        }

        cargarClientes();
        limpiarFormulario();
    }

    /**
     * Limpia selecciones e input del usuario.
     */
    private void limpiarFormulario() // deja el formulario limpio
    {
        if (tablaClientes == null) // si no hay tabla que limpiar
        {
            return; // retorna
        }

        tablaClientes.getSelectionModel().clearSelection(); // quita la fila marcada

        modificarClienteButton.setDisable(true); // desactiva el boton de modificar
        eliminarClienteButton.setDisable(true); // desactiva el boton de eliminar

        idField.clear(); // borro el id escrito
    }

    /**
     * Selecciona a un cliente en base a un ID, o la seleccion de la tabla.
     */
    void seleccionarCliente(Integer id) // trae y marca un cliente
    {
        Cliente seleccionado = null; // el cliente seleccionado

        // Toma la fila seleccionada si viene de la tabla, si viene del ID lo busca en la base de datos
        if (id == null) { // si viene de la tabla

            seleccionado = tablaClientes.getSelectionModel().getSelectedItem(); // la fila seleccioada
        }
        else if (id > 0) { // si vino un id

            seleccionado = clienteDao.buscarPorId(id); // lo busca en la base
        }

        // Si no se encontro a un cliente con ambos metodos, el cliente no existe.
        if (seleccionado == null) {

            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Cliente no encontrado", "El Cliente ingresado no existe en la base de datos.");
            return;
        }

        // Marca el cliente en la tabla, muestra su ID y activa los botones de accion
        tablaClientes.getSelectionModel().select(seleccionado); // se marca en la tabla

        idField.setText(String.valueOf(seleccionado.getId())); // muestra su id

        modificarClienteButton.setDisable(false); // activa el boton de modificar
        eliminarClienteButton.setDisable(false); // activa el boton de eliminar
    }

    /**
     * Boton para guardar dentro del formulario (si guarda o actualiza)
     */
    @FXML
    void onAgregarCliente(ActionEvent event) { // boton de accion para guardar
        if (clienteEnEdicion == null) { // si es un cliente nuevo

            guardarCliente(); // lo guarda
        }
        else { // si es uno que se edita

            actualizarCliente(); // lo actualiza
        }
    }


    /**
     * Boton para eliminar cliente
     */
    @FXML
    void onEliminarCliente(ActionEvent event) { // boton de accion para eliminar
        eliminarCliente(); // lo elimina
    }

    /**
     * Boton para modificar cliente
     */
    @FXML
    void onModificarCliente(ActionEvent event) { // boton de accion para modificar
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem(); // el que tiene marcado en la tabla
        if (seleccionado != null) { // si hay uno en la tabla

            abrirFormulario(seleccionado); // lo abre con sus datos
        }
    }

    /**
     * Boton para agregar nuevo cliente
     */
    @FXML
    void onAgregarNuevoCliente(ActionEvent event) { // boton de accion para añadir un nuevo cliente
        abrirFormulario(null); // abre el formulario en blanco
    }

    /**
     * Abre la ventana del formulario.
     * @param cliente permite cargar un cliente para permitir la modificacion.
     */
    private void abrirFormulario(Cliente cliente) { // abre la ventana del formulario

        try {

            // Carga la vista del formulario
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA + "agregarClienteView.fxml")); // carga el fxml del formulario
            Parent root = loader.load();

            ClienteController formulario = loader.getController(); // el controlador del formulario

            // Si se paso un cliente rellena el formulario
            if (cliente != null) { // si vino uno a editar

                formulario.cargarFormulario(cliente); // lo rellena
            }

            // Configura y muestra la ventana bloqueando la de atras
            Stage ventana = new Stage(); // la ventana nueva
            formulario.ventana = ventana;

            ventana.setTitle(cliente == null ? "Agregar Cliente" : "Modificar Cliente"); // el titulo segun el caso
            ventana.setScene(new Scene(root)); // la vista
            ventana.initOwner(tablaClientes.getScene().getWindow()); // la ventana de atras se queda atras
            ventana.initModality(Modality.WINDOW_MODAL); // se bloquea la otra
            ventana.showAndWait(); // se muestra y espera

            // Al cerrar el formulario actualiza la tabla con los cambios
            cargarClientes();
        }
        catch (IOException e) { // si no se pudo cargar la vista

            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir el formulario", e.getMessage()); // avisa con un error
        }
    }

    /**
     * Rellena el formulario con los datos del cliente a modificar.
     */
    private void cargarFormulario(Cliente cliente) // lo rellena con un cliente
    {
        clienteEnEdicion = cliente; // el que se esta editando

        // Bloquea el rut para que no se pueda cambiar al editar
        if (cliente != null) { // si hay uno
            rutField.setDisable(true); // el rut no se cambia
        }

        rutField.setText(cliente.getRut()); // su rut
        nombreField.setText(cliente.getNombre()); // su nombre
        correoField.setText(cliente.getCorreo()); // su correo
        telefonoField.setText(String.valueOf(cliente.getTelefono())); // su telefono
        direccionField.setText(cliente.getDireccion()); // su direccion

        agregarClienteButton.setText("Modificar Cliente"); // le agrega texto al boton para modificar
    }

    /**
     * Cierra la ventana del formulario
     */
    private void cerrarFormulario() { // cierra el formulario
        ventana.close();
    }

    /**
     * Comprueba la validez de campos en tiempo real utilizando una instancia del objeto para comprobacion.
     */
    private void inicializarValidacion() // valida cada campo en vivo
    {
        clienteSample = new Cliente(); // un cliente para probar los campos
        errorLabel.setText("");

        Utilidades.validarCampo(rutField, errorLabel, t -> clienteSample.setRut(t)); // valida el rut
        Utilidades.validarCampo(nombreField, errorLabel, t -> clienteSample.setNombre(t)); // valida el nombre
        Utilidades.validarCampo(correoField, errorLabel, t -> clienteSample.setCorreo(t)); // valida el correo
        Utilidades.validarCampo(telefonoField, errorLabel, t -> clienteSample.setTelefono(Integer.valueOf(t))); // valida el telefono
        Utilidades.validarCampo(direccionField, errorLabel, t -> clienteSample.setDireccion(t)); // valida la direccion

    }
}