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
public class PedidoController { // clase controlador de pedidos
    /**
     * Ruta de la vista actual.
     */
    private static final String RUTA = "/cl/duoc/gamesfactoryfx/view/pedido/"; // ruta vistas de los pedidos

    /**
     * VISTA PRINCIPAL
     */
    @FXML private TableView<Pedido> tablaPedidos; // tabla lista pedidos
    @FXML private TableColumn<Pedido, Integer> colIdPedido; // columna id pedido
    @FXML private TableColumn<Pedido, String> colCliente; // columna cliente
    @FXML private TableColumn<Pedido, LocalDate> colFechas; // columna fechas
    @FXML private TableColumn<Pedido, String> colProductos; // columna productos
    @FXML private TableColumn<Pedido, Integer> colValor; // columna valor
    @FXML private TableColumn<Pedido, String> colEstado; // columna estado
    @FXML private TextField idField; // campo texto id
    @FXML private Button agregarNuevoPedidoButton; // boton nuevo pedido
    @FXML private Button modificarPedidoButton; // boton modificar pedido
    @FXML private Button eliminarPedidoButton; // boton eliminar pedido

    /**
     * FORMULARIO
     */
    @FXML private TableView<Producto> tablaProductos; // tabla productos
    @FXML private TableView<Cliente> tablaClientes; // tabla clientes
    @FXML private TableColumn<Producto, Integer> colId; // columna id producto
    @FXML private TableColumn<Producto, String> colTipo; // columna tipo
    @FXML private TableColumn<Producto, String> colSku; // columna sku
    @FXML private TableColumn<Producto, String> colNombre; // columna nombre
    @FXML private TableColumn<Producto, String> colAdicional; // columna adicional
    @FXML private TableColumn<Producto, Integer> colPrecio; // columna precio
    @FXML private TableColumn<Producto, Integer> colStock; // columna stock
    @FXML private TableColumn<Producto, Boolean> colUsado; // columna usado
    @FXML private TableColumn<Producto, Boolean> colEspecial; // columna especial
    @FXML private TableColumn<Cliente, Integer> colClienteId; // columna id cliente
    @FXML private TableColumn<Cliente, String> colRut; // columna rut
    @FXML private TableColumn<Cliente, String> colClienteNombre; // columna nombre cliente
    @FXML private TableColumn<Cliente, String> colCorreo; // columna correo
    @FXML private TableColumn<Cliente, Integer> colTelefono; // columna telefono
    @FXML private TableColumn<Cliente, String> colDireccion; // columna direccion
    @FXML private Label clienteLabel; // label cliente seleccionado
    @FXML private Label productosLabel; // label productos agregados
    @FXML private ComboBox<String> estadoBox; // combo estados
    @FXML private Button agregarProductoButton; // boton agregar producto
    @FXML private Button agregarPedidoButton; // boton agregar pedido

    /**
     * Guarda la ventana
     */
    private Stage ventana; // referencia ventana actual

    /**
     * Guarda el cliente que se confirmo para el pedido nuevo
     */
    private Cliente clienteSeleccionado; // cliente elegido

    /**
     * Guarda el pedido al que se le va a modificar el estado
     */
    private Pedido pedidoEnEdicion; // pedido en edicion

    /**
     * El controlador consume SOLO los Repositories (capa que centraliza el
     * acceso a datos). Las implementaciones concretas de los DAO se inyectan
     * aqui, de modo que la logica no depende de como se guardan los datos.
     */
    private final PedidoRepository pedidoDao = new MySqlPedidoRepository(new PedidoDaoMySql()); // repo pedidos
    private final ProductoRepository productoDao = new MySqlProductoRepository(new ProductoDaoMySql()); // repo productos
    private final ClienteRepository clienteDao = new MySqlClienteRepository(new ClienteDaoMySql()); // repo clientes

    /**
     * Listas que mantienen los pedidos y productos mostrados en las tablas
     */
    private final ObservableList<Pedido> pedidos = FXCollections.observableArrayList(); // lista observable pedidos
    private final ObservableList<Producto> productos = FXCollections.observableArrayList(); // lista observable productos

    /**
     * Guarda el ID y nombre de cada cliente para mostrarlo rapido en la tabla
     */
    private final Map<Integer, String> nombresClientes = new HashMap<>(); // mapa id->nombre cliente

    /**
     * Productos que se van agregando al pedido en el formulario
     */
    private final ArrayList<Producto> productosPedido = new ArrayList<>(); // productos del pedido actual

    @FXML
    public void initialize() throws VistaException // inicializa controlador
    {
        // Vista de tabla
        if (tablaPedidos != null) // si existe tabla pedidos
        {
            iniciarVista(); // inicia vista principal
        }

        // Vista del formulario
        if (tablaProductos != null) // si existe tabla productos
        {
            iniciarFormulario(); // inicia formulario
        }
    }

    /**
     * Configura las columnas, el buscador por ID y los eventos de la tabla principal
     */
    private void iniciarVista() throws VistaException // configura vista principal
    {
        if (!pedidoDao.getConectado()) // si no hay conexion
        {
            throw new VistaException("Error al cargar la vista, retornando al menu principal."); // lanza excepcion vista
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

        tablaPedidos.setItems(pedidos); // asigna items a tabla
        Utilidades.restringirFieldIntegerPos(idField); // restringe campo a enteros positivos

        // Selecciona el pedido cuyo ID se escribe en el campo.
        idField.textProperty().addListener((obs, oldv, newv) -> {
            Pedido encontrado = pedidos.stream() // busca en lista
                    .filter(p -> String.valueOf(p.getId()).equals(newv)) // filtra por id
                    .findFirst() // primera coincidencia
                    .orElse(null);

            if (encontrado == null) // si no encontro
            {
                tablaPedidos.getSelectionModel().clearSelection(); // limpia seleccion
            }
            else
            {
                tablaPedidos.getSelectionModel().select(encontrado); // selecciona encontrado
                tablaPedidos.scrollTo(encontrado); // scroll a encontrado
            }
        });

        // Asigna el ID al campo de texto.
        tablaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, olds, news) -> {
            if (news != null) { // si hay item nuevo

                idField.setText(String.valueOf(news.getId())); // pone id en campo
            }
        });

        // Quita la seleccion al hacer click en una fila vacia.
        tablaPedidos.setRowFactory(tv -> { // factory filas personalizado
            TableRow<Pedido> fila = new TableRow<>(); // nueva fila
            fila.setOnMouseClicked(event -> { // click en fila
                if (fila.isEmpty()) { // si fila vacia

                    tablaPedidos.getSelectionModel().clearSelection(); // limpia seleccion
                    idField.clear(); // limpia campo id
                }
            });
            return fila; // devuelve fila
        });

        // Desactiva los botones de eliminar y modificar mientras no haya un pedido seleccionado
        eliminarPedidoButton.disableProperty().bind(tablaPedidos.getSelectionModel().selectedItemProperty().isNull());
        modificarPedidoButton.disableProperty().bind(tablaPedidos.getSelectionModel().selectedItemProperty().isNull());

        cargarPedidos(); // carga pedidos en tabla
    }

    /**
     * Configura las tablas de productos y clientes dentro del formulario para crear un pedido
     */
    private void iniciarFormulario() // configura formulario
    {
        // CLIENTE
        colClienteId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colClienteNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        cargarClientes(); // carga clientes en tabla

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

        // Seleccion multiple
        tablaProductos.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        tablaProductos.setItems(productos);
        cargarProductos(); // carga productos en tabla
    }

    private void cargarPedidos() // carga lista pedidos
    {
        try
        {
            nombresClientes.clear();
            List<Cliente> clientes = clienteDao.listarTodos(); // obtiene todos clientes
            if (clientes != null) // si hay clientes
            {
                clientes.forEach(c -> nombresClientes.put(c.getId(), c.getNombre())); // llena mapa id->nombre
            }

            pedidos.setAll(pedidoDao.listarTodos()); // setea lista pedidos
        }
        catch (Exception e) // atrapa cualquier error
        {
            mostrarErrorCarga(e); // muestra error carga
        }
    }

    private void cargarClientes() // carga lista clientes
    {
        try
        {
            List<Cliente> clientes = clienteDao.listarTodos(); // obtiene todos clientes
            if (clientes != null) // si hay clientes
            {
                tablaClientes.getItems().setAll(clientes); // setea items tabla
            }
        }
        catch (Exception e) // atrapa cualquier error
        {
            mostrarErrorCarga(e); // muestra error carga
        }
    }

    private void cargarProductos() // carga lista productos
    {
        try
        {
            productoDao.actualizarEstados(); // actualiza estados productos
            List<Producto> lista = productoDao.listarTodos(); // obtiene todos productos
            if (lista != null) // si hay productos
            {
                lista.forEach(p -> p.calcularStock(lista)); // calcula stock cada uno
                productos.setAll(lista.stream().filter(p -> p.getEstado().equals("Disponible")).toList()); // filtra disponibles
            }
        }
        catch (Exception e) // atrapa cualquier error
        {
            mostrarErrorCarga(e); // muestra error carga
        }
    }

    private void mostrarErrorCarga(Exception e) // muestra alerta error carga
    {
        Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar la base de datos: ", // alerta error
                e + "\n\nPor favor, comuniquese con el administrador");
    }

    @FXML
    void onAgregarNuevoPedido(ActionEvent event) // boton de accion para nuevo pedido
    {
        try
        {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA + "agregarPedidoView.fxml")); // carga fxml
            Parent root = loader.load(); // carga vista

            mostrarVentana(loader.getController(), root, "Agregar Pedido");
        }
        catch (IOException e) // atrapa error
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir el formulario", e.getMessage()); // alerta error
        }
    }

    private void mostrarVentana(PedidoController formulario, Parent root, String titulo)
    {
        Stage nuevaVentana = new Stage(); // nueva ventana
        formulario.ventana = nuevaVentana; // guarda referencia

        nuevaVentana.setTitle(titulo); // pone titulo
        nuevaVentana.setScene(new Scene(root)); // pone escena
        nuevaVentana.initOwner(tablaPedidos.getScene().getWindow()); // dueño ventana principal
        nuevaVentana.initModality(Modality.WINDOW_MODAL); // modalidad ventana
        nuevaVentana.showAndWait(); // muestra y espera

        cargarPedidos(); // recarga pedidos al cerrar
    }

    @FXML
    void onConfirmarCliente(ActionEvent event) // handler confirma cliente
    {
        Cliente cliente = tablaClientes.getSelectionModel().getSelectedItem(); // cliente seleccionado

        if (cliente == null) // si no hay seleccion
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Sin seleccion", "Seleccione un cliente en la tabla."); // alerta warning
            return;
        }

        clienteSeleccionado = cliente; // guarda cliente
        clienteLabel.setText("Cliente seleccionado: " + cliente.getNombre() + " (" + cliente.getRut() + ")"); // actualiza label
    }

    /**
     * Agrega al pedido todos los productos seleccionados en la tabla.
     */
    @FXML
    void onAgregarProducto(ActionEvent event) // boton de accion
    {
        // Productos seleccionados de la tabla que no sean nulos como una lista.
        List<Producto> seleccion = tablaProductos.getSelectionModel().getSelectedItems().stream() // seleccionados no nulos
                .filter(Objects::nonNull)
                .toList();

        if (seleccion.isEmpty()) // si esta vacio
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Sin seleccion",
                    "Seleccione uno o mas productos en la tabla."); // alerta warning
            return;
        }

        for (Producto producto : seleccion) // recorre seleccionados
        {
            // Una unidad por producto, no se repiten.
            Boolean yaAgregado = productosPedido.stream() // verifica si ya esta
                    .anyMatch(p -> p.getId().equals(producto.getId()));

            if (!yaAgregado) // si no agregado
            {
                productosPedido.add(producto); // agrega a lista
            }
        }

        tablaProductos.getSelectionModel().clearSelection(); // limpia seleccion tabla
        actualizarProductosPedido(); // actualiza label productos

        String nombres = "";
        for (Integer i = 0; i < productosPedido.size(); i++) // recorre productos pedido
        {
            nombres += productosPedido.get(i).getNombre() + " - ID: " +  productosPedido.get(i).getId() + "\n"; // concatena nombre e id
        }

        Utilidades.mostrarAlerta(Alert.AlertType.INFORMATION, "Productos en el pedido: ", nombres); // alerta info productos
    }

    @FXML
    void onQuitarProducto(ActionEvent event) // boton de accion
    {
        List<Producto> seleccion = tablaProductos.getSelectionModel().getSelectedItems().stream() // seleccionados tabla
                .filter(Objects::nonNull)
                .toList();

        if (seleccion.isEmpty()) // si esta vacio
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Sin seleccion",
                    "Seleccione uno o mas productos de la tabla para quitarlos del pedido."); // alerta warning
            return; // sale
        }

        if (!productosPedido.removeAll(seleccion)) // intenta quitar todos
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios",
                    "Los productos seleccionados no estan en el pedido."); // alerta warning
            return;
        }

        tablaProductos.getSelectionModel().clearSelection(); // limpia seleccion
        actualizarProductosPedido(); // actualiza label
    }

    private void actualizarProductosPedido() // actualiza label productos pedido
    {
        String lista = ""; // string vacio
        for (int i = 0; i < productosPedido.size(); i++) // recorre productos
        {
            Producto producto = productosPedido.get(i); // producto actual
            lista += producto.getNombre() + " - ID: " + producto.getId() + " - $" + producto.getPrecioFinal(); // agrega info

            if (i < productosPedido.size() - 1) // si no es ultimo
            {
                lista += ", "; // agrega separador
            }
        }

        productosLabel.setText("Productos agregados: " + (lista.isEmpty() ? "ninguno" : lista)); // setea label

        int total = productosPedido.stream().mapToInt(Producto::getPrecioFinal).sum(); // suma precios
        agregarPedidoButton.setText("Agregar Pedido (" + productosPedido.size() + " productos, $" + total + ")"); // actualiza boton
    }

    @FXML
    void onAgregarPedido(ActionEvent event) // agregar pedido
    {
        if (clienteSeleccionado == null || productosPedido.isEmpty()) // valida cliente y productos
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "No se pudo agregar el Pedido",
                    "Confirme un cliente y agregue al menos un producto."); // alerta warning
            return;
        }

        if (!pedidoDao.getConectado()) // verifica conexion
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos",
                    "Error de conexion, no se pudieron guardar los cambios."); // alerta error
            return;
        }

        try
        {
            Pedido pedido = new Pedido( // crea nuevo pedido
                    null,
                    clienteSeleccionado.getId(),
                    new ArrayList<>(productosPedido),
                    LocalDate.now(),
                    "Procesando"
            );

            pedidoDao.insertar(pedido); // inserta en base
            productoDao.actualizarEstados(); // actualiza estados

            if (ventana != null) // si hay ventana
            {
                ventana.close(); // cierra ventana
            }
        }
        catch (Exception e) // atrapa error
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "No se pudo agregar el Pedido", e.getMessage()); // alerta error
        }
    }

    @FXML
    void onModificarPedido(ActionEvent event) // modificar pedido
    {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem(); // pedido seleccionado

        if (seleccionado == null) // si seleccionado es null
        {
            return;
        }

        try
        {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA + "modificarPedidoView.fxml")); // carga fxml
            Parent root = loader.load(); // carga vista

            PedidoController formulario = loader.getController(); // obtiene controlador
            formulario.cargarEstado(seleccionado); // carga estado

            mostrarVentana(formulario, root, "Modificar Pedido"); // muestra ventana
        }
        catch (IOException e) // atrapa error io
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir el formulario", e.getMessage()); // alerta error
        }
    }

    private void cargarEstado(Pedido pedido) // carga estado en formulario
    {
        pedidoEnEdicion = pedido; // guarda pedido
        estadoBox.getItems().setAll(pedido.ESTADOS_DISPONIBLES); // setea estados disponibles
        estadoBox.getItems().remove("En espera"); // quita en espera
        estadoBox.setValue(pedido.getEstado()); // selecciona actual
    }

    @FXML
    void onGuardarEstado(ActionEvent event) // guardar estado
    {
        if (!pedidoDao.getConectado()) // verifica conexion
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos",
                    "Error de conexion, no se pudieron guardar los cambios."); // alerta error
            return;
        }

        pedidoEnEdicion.setEstado(estadoBox.getValue()); // setea nuevo estado
        pedidoDao.actualizar(pedidoEnEdicion); // actualiza en base
        ventana.close(); // cierra ventana
    }

    @FXML
    void onEliminarPedido(ActionEvent event) // eliminar pedido
    {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem(); // pedido seleccionado

        if (seleccionado == null) // si es null
        {
            return;
        }

        if (!pedidoDao.getConectado()) // verifica conexion
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos",
                    "Error de conexion, no se pudieron guardar los cambios."); // alerta error
            return;
        }

        pedidoDao.eliminar(seleccionado.getId()); // elimina de base
        productoDao.actualizarEstados(); // actualiza estados
        idField.clear(); // limpia campo id
        cargarPedidos(); // recarga lista
    }
}