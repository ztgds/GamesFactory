package cl.duoc.gamesfactoryfx.controller;

import cl.duoc.gamesfactoryfx.common.Utilidades;
import cl.duoc.gamesfactoryfx.dao.VistaException;
import cl.duoc.gamesfactoryfx.dao.clientes.ClienteDaoMySql;
import cl.duoc.gamesfactoryfx.dao.compras.PedidoDaoMySql;
import cl.duoc.gamesfactoryfx.dao.productos.ProductoDaoMySql;
import cl.duoc.gamesfactoryfx.repository.MySqlClienteRepository;
import cl.duoc.gamesfactoryfx.repository.MySqlPedidoRepository;
import cl.duoc.gamesfactoryfx.repository.MySqlProductoRepository;
import cl.duoc.gamesfactoryfx.repository.ClienteRepository;
import cl.duoc.gamesfactoryfx.repository.PedidoRepository;
import cl.duoc.gamesfactoryfx.repository.ProductoRepository;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;
import cl.duoc.gamesfactoryfx.model.compras.Pedido;
import cl.duoc.gamesfactoryfx.model.productos.Producto;
import javafx.beans.property.ReadOnlyStringWrapper;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Controlador que maneja la pantalla de pedidos
 */
public class PedidoController {
    /**
     * Ruta de la vista actual.
     */
    private static final String RUTA = "/cl/duoc/gamesfactoryfx/view/pedido/";

    /**
     * VISTA PRINCIPAL
     */
    @FXML private TableView<Pedido> tablaPedidos;
    @FXML private TableColumn<Pedido, Integer> colIdPedido;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, LocalDate> colFechas;
    @FXML private TableColumn<Pedido, String> colProductos;
    @FXML private TableColumn<Pedido, Integer> colValor;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TextField idField;
    @FXML private Button agregarNuevoPedidoButton;
    @FXML private Button modificarPedidoButton;
    @FXML private Button eliminarPedidoButton;

    /**
     * FORMULARIO
     */
    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Producto, Integer> colId;
    @FXML private TableColumn<Producto, String> colTipo;
    @FXML private TableColumn<Producto, String> colSku;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colAdicional;
    @FXML private TableColumn<Producto, Integer> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, Boolean> colUsado;
    @FXML private TableColumn<Producto, Boolean> colEspecial;
    @FXML private TableColumn<Cliente, Integer> colClienteId;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colClienteNombre;
    @FXML private TableColumn<Cliente, String> colCorreo;
    @FXML private TableColumn<Cliente, Integer> colTelefono;
    @FXML private TableColumn<Cliente, String> colDireccion;
    @FXML private Label clienteLabel;
    @FXML private Label productosLabel;
    @FXML private ComboBox<String> estadoBox;
    @FXML private Button agregarProductoButton;
    @FXML private Button agregarPedidoButton;

    /**
     * Guarda la ventana
     */
    private Stage ventana;

    /**
     * Guarda el cliente que se confirmo para el pedido nuevo
     */
    private Cliente clienteSeleccionado;

    /**
     * Guarda el pedido al que se le va a modificar el estado
     */
    private Pedido pedidoEnEdicion;

    /**
     * El controlador consume SOLO los Repositories (capa que centraliza el
     * acceso a datos). Las implementaciones concretas de los DAO se inyectan
     * aqui, de modo que la logica no depende de como se guardan los datos.
     */
    private final PedidoRepository pedidoDao = new MySqlPedidoRepository(new PedidoDaoMySql());
    private final ProductoRepository productoDao = new MySqlProductoRepository(new ProductoDaoMySql());
    private final ClienteRepository clienteDao = new MySqlClienteRepository(new ClienteDaoMySql());

    /**
     * Listas que mantienen los pedidos y productos mostrados en las tablas
     */
    private final ObservableList<Pedido> pedidos = FXCollections.observableArrayList();
    private final ObservableList<Producto> productos = FXCollections.observableArrayList();

    /**
     * Guarda el ID y nombre de cada cliente para mostrarlo rapido en la tabla
     */
    private final Map<Integer, String> nombresClientes = new HashMap<>();

    /**
     * Productos que se van agregando al pedido en el formulario
     */
    private final ArrayList<Producto> productosPedido = new ArrayList<>();

    @FXML
    public void initialize() throws VistaException
    {
        // Vista de tabla
        if (tablaPedidos != null)
        {
            iniciarVista();
        }

        // Vista del formulario
        if (tablaProductos != null)
        {
            iniciarFormulario();
        }
    }

    /**
     * Configura las columnas, el buscador por ID y los eventos de la tabla principal
     */
    private void iniciarVista() throws VistaException
    {
        if (!pedidoDao.getConectado())
        {
            throw new VistaException("Error al cargar la vista, retornando al menu principal.");
        }

        colIdPedido.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFechas.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colValor.setCellValueFactory(new PropertyValueFactory<>("precioFinal"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        // Busca el nombre del cliente usando su ID para mostrarlo en la columna
        colCliente.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                nombresClientes.getOrDefault(c.getValue().getIdCliente(), "Desconocido")));

        // Junta los nombres de todos los productos del pedido separados por una coma
        colProductos.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getProductos().stream()
                        .map(Producto::getNombre)
                        .collect(Collectors.joining(", "))));

        tablaPedidos.setItems(pedidos);
        Utilidades.restringirFieldIntegerPos(idField);

        // Selecciona el pedido cuyo ID se escribe en el campo.
        idField.textProperty().addListener((obs, oldv, newv) -> {
            Pedido encontrado = pedidos.stream()
                    .filter(p -> String.valueOf(p.getId()).equals(newv))
                    .findFirst()
                    .orElse(null);

            if (encontrado == null)
            {
                tablaPedidos.getSelectionModel().clearSelection();
            }
            else
            {
                tablaPedidos.getSelectionModel().select(encontrado);
                tablaPedidos.scrollTo(encontrado);
            }
        });

        // Asigna el ID al campo de texto.
        tablaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, olds, news) -> {
            if (news != null) {

                idField.setText(String.valueOf(news.getId()));
            }
        });

        // Quita la seleccion al hacer click en una fila vacia.
        tablaPedidos.setRowFactory(tv -> {
            TableRow<Pedido> fila = new TableRow<>();
            fila.setOnMouseClicked(event -> {
                if (fila.isEmpty()) {

                    tablaPedidos.getSelectionModel().clearSelection();
                    idField.clear();
                }
            });
            return fila;
        });

        // Desactiva los botones de eliminar y modificar mientras no haya un pedido seleccionado
        eliminarPedidoButton.disableProperty().bind(tablaPedidos.getSelectionModel().selectedItemProperty().isNull());
        modificarPedidoButton.disableProperty().bind(tablaPedidos.getSelectionModel().selectedItemProperty().isNull());

        cargarPedidos();
    }

    /**
     * Configura las tablas de productos y clientes dentro del formulario para crear un pedido
     */
    private void iniciarFormulario()
    {
        // CLIENTE
        colClienteId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colClienteNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        cargarClientes();

        // PRODUCTO
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoString"));
        colSku.setCellValueFactory(new PropertyValueFactory<>("sku"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioFinal"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colUsado.setCellValueFactory(new PropertyValueFactory<>("usado"));
        colEspecial.setCellValueFactory(new PropertyValueFactory<>("edicionEspecial"));
        colAdicional.setCellValueFactory(new PropertyValueFactory<>("informacionAdicional"));

        // Seleccion multiple con Ctrl + click.
        tablaProductos.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        tablaProductos.setItems(productos);
        cargarProductos();
    }

    private void cargarPedidos()
    {
        try
        {
            nombresClientes.clear();
            List<Cliente> clientes = clienteDao.listarTodos();
            if (clientes != null)
            {
                clientes.forEach(c -> nombresClientes.put(c.getId(), c.getNombre()));
            }

            pedidos.setAll(pedidoDao.listarTodos());
        }
        catch (Exception e)
        {
            mostrarErrorCarga(e);
        }
    }

    private void cargarClientes()
    {
        try
        {
            List<Cliente> clientes = clienteDao.listarTodos();
            if (clientes != null)
            {
                tablaClientes.getItems().setAll(clientes);
            }
        }
        catch (Exception e)
        {
            mostrarErrorCarga(e);
        }
    }

    private void cargarProductos()
    {
        try
        {
            productoDao.actualizarEstados();
            List<Producto> lista = productoDao.listarTodos();
            if (lista != null)
            {
                lista.forEach(p -> p.calcularStock(lista));
                productos.setAll(lista.stream().filter(p -> p.getEstado().equals("Disponible")).toList());
            }
        }
        catch (Exception e)
        {
            mostrarErrorCarga(e);
        }
    }

    private void mostrarErrorCarga(Exception e)
    {
        Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar la base de datos: ",
                e + "\n\nPor favor, comuniquese con el administrador");
    }

    @FXML
    void onAgregarNuevoPedido(ActionEvent event)
    {
        try
        {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA + "agregarPedidoView.fxml"));
            Parent root = loader.load();

            mostrarVentana(loader.getController(), root, "Agregar Pedido");
        }
        catch (IOException e)
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir el formulario", e.getMessage());
        }
    }

    private void mostrarVentana(PedidoController formulario, Parent root, String titulo)
    {
        Stage nuevaVentana = new Stage();
        formulario.ventana = nuevaVentana;

        nuevaVentana.setTitle(titulo);
        nuevaVentana.setScene(new Scene(root));
        nuevaVentana.initOwner(tablaPedidos.getScene().getWindow());
        nuevaVentana.initModality(Modality.WINDOW_MODAL);
        nuevaVentana.showAndWait();

        cargarPedidos();
    }

    @FXML
    void onConfirmarCliente(ActionEvent event)
    {
        Cliente cliente = tablaClientes.getSelectionModel().getSelectedItem();

        if (cliente == null)
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Sin seleccion", "Seleccione un cliente en la tabla.");
            return;
        }

        clienteSeleccionado = cliente;
        clienteLabel.setText("Cliente seleccionado: " + cliente.getNombre() + " (" + cliente.getRut() + ")");
    }

    /**
     * Agrega al pedido todos los productos seleccionados en la tabla.
     */
    @FXML
    void onAgregarProducto(ActionEvent event)
    {
        // Productos seleccionados de la tabla que no sean nulos como una lista.
        List<Producto> seleccion = tablaProductos.getSelectionModel().getSelectedItems().stream()
                .filter(Objects::nonNull)
                .toList();

        if (seleccion.isEmpty())
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Sin seleccion",
                    "Seleccione uno o mas productos en la tabla.");
            return;
        }

        for (Producto producto : seleccion)
        {
            // Una unidad por producto, no se repiten.
            Boolean yaAgregado = productosPedido.stream()
                    .anyMatch(p -> p.getId().equals(producto.getId()));

            if (!yaAgregado)
            {
                productosPedido.add(producto);
            }
        }

        tablaProductos.getSelectionModel().clearSelection();
        actualizarProductosPedido();

        String nombres = "";
        for (Integer i = 0; i < productosPedido.size(); i++)
        {
            nombres += productosPedido.get(i).getNombre() + " - ID: " +  productosPedido.get(i).getId() + "\n";
        }

        Utilidades.mostrarAlerta(Alert.AlertType.INFORMATION, "Productos en el pedido: ", nombres);
    }

    @FXML
    void onQuitarProducto(ActionEvent event)
    {
        List<Producto> seleccion = tablaProductos.getSelectionModel().getSelectedItems().stream()
                .filter(Objects::nonNull)
                .toList();

        if (seleccion.isEmpty())
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Sin seleccion",
                    "Seleccione uno o mas productos de la tabla para quitarlos del pedido.");
            return;
        }

        if (!productosPedido.removeAll(seleccion))
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios",
                    "Los productos seleccionados no estan en el pedido.");
            return;
        }

        tablaProductos.getSelectionModel().clearSelection();
        actualizarProductosPedido();
    }

    private void actualizarProductosPedido()
    {
        String lista = "";
        for (int i = 0; i < productosPedido.size(); i++)
        {
            Producto producto = productosPedido.get(i);
            lista += producto.getNombre() + " - ID: " + producto.getId() + " - $" + producto.getPrecioFinal();

            if (i < productosPedido.size() - 1)
            {
                lista += ", ";
            }
        }

        productosLabel.setText("Productos agregados: " + (lista.isEmpty() ? "ninguno" : lista));

        int total = productosPedido.stream().mapToInt(Producto::getPrecioFinal).sum();
        agregarPedidoButton.setText("Agregar Pedido (" + productosPedido.size() + " productos, $" + total + ")");
    }

    @FXML
    void onAgregarPedido(ActionEvent event)
    {
        if (clienteSeleccionado == null || productosPedido.isEmpty())
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "No se pudo agregar el Pedido",
                    "Confirme un cliente y agregue al menos un producto.");
            return;
        }

        if (!pedidoDao.getConectado())
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos",
                    "Error de conexion, no se pudieron guardar los cambios.");
            return;
        }

        try
        {
            Pedido pedido = new Pedido(
                    null,
                    clienteSeleccionado.getId(),
                    new ArrayList<>(productosPedido),
                    LocalDate.now(),
                    "Procesando"
            );

            pedidoDao.insertar(pedido);
            productoDao.actualizarEstados();

            if (ventana != null)
            {
                ventana.close();
            }
        }
        catch (Exception e)
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "No se pudo agregar el Pedido", e.getMessage());
        }
    }

    @FXML
    void onModificarPedido(ActionEvent event)
    {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();

        if (seleccionado == null)
        {
            return;
        }

        try
        {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA + "modificarPedidoView.fxml"));
            Parent root = loader.load();

            PedidoController formulario = loader.getController();
            formulario.cargarEstado(seleccionado);

            mostrarVentana(formulario, root, "Modificar Pedido");
        }
        catch (IOException e)
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir el formulario", e.getMessage());
        }
    }

    private void cargarEstado(Pedido pedido)
    {
        pedidoEnEdicion = pedido;
        estadoBox.getItems().setAll(pedido.ESTADOS_DISPONIBLES);
        estadoBox.getItems().remove("En espera");
        estadoBox.setValue(pedido.getEstado());
    }

    @FXML
    void onGuardarEstado(ActionEvent event)
    {
        if (!pedidoDao.getConectado())
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos",
                    "Error de conexion, no se pudieron guardar los cambios.");
            return;
        }

        pedidoEnEdicion.setEstado(estadoBox.getValue());
        pedidoDao.actualizar(pedidoEnEdicion);
        ventana.close();
    }

    @FXML
    void onEliminarPedido(ActionEvent event)
    {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();

        if (seleccionado == null)
        {
            return;
        }

        if (!pedidoDao.getConectado())
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos",
                    "Error de conexion, no se pudieron guardar los cambios.");
            return;
        }

        pedidoDao.eliminar(seleccionado.getId());
        productoDao.actualizarEstados();
        idField.clear();
        cargarPedidos();
    }
}