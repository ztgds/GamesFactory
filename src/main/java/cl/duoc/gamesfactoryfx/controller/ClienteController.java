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

public class ClienteController
{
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
    private TableView<Cliente> tablaClientes;

    private final ClienteDao clienteDao = new ClienteDaoMySql();
    private final ObservableList<Cliente> datos = FXCollections.observableArrayList();

    @FXML
    public void initialize()
    {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        tablaClientes.setItems(datos);

        restringirFieldIntegerPos(idField);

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
                datos.setAll(clientes);
            }
        }
        catch (Exception e)
        {
            // Si un valor en la base de datos es incorrecto
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar la base de datos: ", (e+"\n"+"\n Por favor, comuniquese con el administrador"));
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
                mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
                return;
            }

            cargarClientes();
            limpiarFormulario();
        }
        catch (IllegalArgumentException e)
        {
            mostrarAlerta(Alert.AlertType.WARNING, "No se pudo agregar Cliente", e.getMessage());
        }
    }

    @FXML
    private void actualizarCliente()
    {
        // Obtener cliente por la seleccion
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();

        // Si no hay nada seleccionado, intenta obtenerlo por el campo de ID
        if (seleccionado == null)
        {
            seleccionado = datos.get(Integer.parseInt(idField.getText()));
        }

        // Check final, si no existe en ambos no se procede.
        if (seleccionado == null)
        {
            return;
        }

        final Integer id = seleccionado.getId();

        Cliente cliente = null;

        try
        {
            cliente = new Cliente (
                    id,
                    rutField.getText().trim(),
                    nombreField.getText().trim(),
                    correoField.getText().trim(),
                    Integer.parseInt(telefonoField.getText().trim()),
                    direccionField.getText().trim()
            );

            clienteDao.actualizar(cliente);
            if (!clienteDao.getConectado())
            {
                mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
                return;
            }

            cargarClientes();
            limpiarFormulario();
        }
        catch (IllegalArgumentException e)
        {
            mostrarAlerta(Alert.AlertType.WARNING, "Error al actualizar Cliente", e.getMessage());
        }
    }

    /**
     * Elimina a un cliente en base a su ID o a la seleccion.
     */
    @FXML
    private void eliminarCliente()
    {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();

        if (seleccionado == null)
        {
            final Integer id = Integer.parseInt(idField.getText());
            seleccionado = datos.get(id);
        }

        if (seleccionado == null)
        {
            return;
        }

        clienteDao.eliminar(seleccionado.getId());
        if (!clienteDao.getConectado())
        {
            mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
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
        rutField.clear();
        nombreField.clear();
        correoField.clear();
        telefonoField.clear();
        direccionField.clear();

        tablaClientes.getSelectionModel().clearSelection();

        // Solo permite agregar a menos que se seleccione un cliente.
        agregarClienteButton.setDisable(false);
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

        if (id == null)
        {
            seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        }
        else if (id > 0)
        {
            seleccionado = clienteDao.buscarPorId(id);
        }

        // Si no se encontro a un cliente con ambos metodos, el cliente no existe.
        if (seleccionado == null)
        {
            mostrarAlerta(Alert.AlertType.WARNING, "Cliente no encontrado", "El Cliente ingresado no existe en la base de datos.");
            return;
        }

        tablaClientes.getSelectionModel().select(seleccionado);

        rutField.setText(String.valueOf(seleccionado.getRut()));
        idField.setText(String.valueOf(seleccionado.getId()));
        nombreField.setText(seleccionado.getNombre());
        correoField.setText(seleccionado.getCorreo());
        telefonoField.setText(String.valueOf(seleccionado.getTelefono()));
        direccionField.setText(seleccionado.getDireccion());

        agregarClienteButton.setDisable(true);
        modificarClienteButton.setDisable(false);
        eliminarClienteButton.setDisable(false);
    }

    /**
     * Muestra una alerta en pantalla.
     */
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje)
    {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    /**
     * Restringe un TextField para que solo permita valores numericos Integer positivos.
     */
    private void restringirFieldIntegerPos(TextField field)
    {
        field.setTextFormatter(new TextFormatter<>(change ->
            change.getControlNewText().matches("^(0|[1-9]\\d*)?$") ? change : null
        ));
    }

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

    @FXML
    void onAgregarNuevoCliente(ActionEvent event) {
        System.out.println("ABRIR VENTANA AQUI");
    }
}