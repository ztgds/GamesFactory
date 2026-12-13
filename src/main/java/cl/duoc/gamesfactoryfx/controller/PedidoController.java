package cl.duoc.gamesfactoryfx.controller;

import cl.duoc.gamesfactoryfx.common.Utilidades;
import cl.duoc.gamesfactoryfx.dao.clientes.ClienteDao;
import cl.duoc.gamesfactoryfx.dao.clientes.ClienteDaoMySql;
import cl.duoc.gamesfactoryfx.dao.compras.PedidoDao;
import cl.duoc.gamesfactoryfx.dao.compras.PedidoDaoMySql;
import cl.duoc.gamesfactoryfx.dao.productos.ProductoDao;
import cl.duoc.gamesfactoryfx.dao.productos.ProductoDaoMySql;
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

public class PedidoController
{
    /**
     * Ruta de la vista actual.
     */
    private static final String RUTA = "/cl/duoc/gamesfactoryfx/view/pedido/";

    // VISTA PRINCIPAL (tabla de pedidos)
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

    // FORMULARIO (seleccion de productos y cliente)
    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, Integer> colId;
    @FXML private TableColumn<Producto, String> colTipo;
    @FXML private TableColumn<Producto, String> colSku;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colAdicional;
    @FXML private TableColumn<Producto, Integer> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, Boolean> colUsado;
    @FXML private TableColumn<Producto, Boolean> colEspecial;
    @FXML private TextField idClienteField;
    @FXML private Button agregarProductoButton;
    @FXML private Button agregarPedidoButton;

    private Stage ventana;

    private final PedidoDao pedidoDao = new PedidoDaoMySql();
    private final ProductoDao productoDao = new ProductoDaoMySql();
    private final ClienteDao clienteDao = new ClienteDaoMySql();

    private final ObservableList<Pedido> pedidos = FXCollections.observableArrayList();
    private final ObservableList<Producto> productos = FXCollections.observableArrayList();
    private final Map<Integer, String> nombresClientes = new HashMap<>();

    // Productos que se van agregando al pedido en el formulario.
    private final ArrayList<Producto> productosPedido = new ArrayList<>();

    @FXML
    public void initialize()
    {
        // La misma clase controla ambas vistas, cada una inyecta solo sus propios elementos.
        if (tablaPedidos != null)
        {
            iniciarTablaPedidos();
        }

        if (tablaProductos != null)
        {
            iniciarFormulario();
        }
    }

    private void iniciarTablaPedidos()
    {
        colIdPedido.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFechas.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colValor.setCellValueFactory(new PropertyValueFactory<>("precioFinal"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        colCliente.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                nombresClientes.getOrDefault(c.getValue().getIdCliente(), "Desconocido")));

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

        tablaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, olds, news) -> {
            if (news != null)
            {
                idField.setText(String.valueOf(news.getId()));
            }
        });

        // Quita la seleccion al hacer click en una fila vacia.
        tablaPedidos.setRowFactory(tv -> {
            TableRow<Pedido> fila = new TableRow<>();
            fila.setOnMouseClicked(event -> {
                if (fila.isEmpty())
                {
                    tablaPedidos.getSelectionModel().clearSelection();
                    idField.clear();
                }
            });
            return fila;
        });

        eliminarPedidoButton.disableProperty().bind(
                tablaPedidos.getSelectionModel().selectedItemProperty().isNull());

        // La modificacion de pedidos todavia no esta implementada.
        modificarPedidoButton.setDisable(true);

        cargarPedidos();
    }

    private void iniciarFormulario()
    {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoString"));
        colSku.setCellValueFactory(new PropertyValueFactory<>("sku"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioFinal"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colUsado.setCellValueFactory(new PropertyValueFactory<>("usado"));
        colEspecial.setCellValueFactory(new PropertyValueFactory<>("edicionEspecial"));
        colAdicional.setCellValueFactory(new PropertyValueFactory<>("informacionAdicional"));

        // Seleccion multiple con Ctrl + click o Shift + click.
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

    /**
     * Busca un cliente por su ID o por su correo. Retorna null si no existe.
     */
    private Cliente buscarCliente(String texto)
    {
        List<Cliente> clientes = clienteDao.listarTodos();
        if (clientes == null)
        {
            return null;
        }

        return clientes.stream()
                .filter(c -> String.valueOf(c.getId()).equals(texto) || c.getCorreo().equalsIgnoreCase(texto))
                .findFirst()
                .orElse(null);
    }

    private void cargarProductos()
    {
        try
        {
            List<Producto> lista = productoDao.listarTodos();
            if (lista != null)
            {
                // Solo se ofrecen productos con stock.
                productos.setAll(lista.stream().filter(p -> p.getStock() > 0).toList());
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

            PedidoController formulario = loader.getController();

            Stage nuevaVentana = new Stage();
            formulario.ventana = nuevaVentana;

            nuevaVentana.setTitle("Agregar Pedido");
            nuevaVentana.setScene(new Scene(root));
            nuevaVentana.initOwner(tablaPedidos.getScene().getWindow());
            nuevaVentana.initModality(Modality.WINDOW_MODAL);
            nuevaVentana.showAndWait();

            cargarPedidos();
        }
        catch (IOException e)
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir el formulario", e.getMessage());
        }
    }

    /**
     * Agrega al pedido todos los productos seleccionados en la tabla.
     */
    @FXML
    void onAgregarProducto(ActionEvent event)
    {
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
            boolean yaAgregado = productosPedido.stream()
                    .anyMatch(p -> p.getId().equals(producto.getId()));

            if (!yaAgregado)
            {
                productosPedido.add(producto);
            }
        }

        tablaProductos.getSelectionModel().clearSelection();

        int total = productosPedido.stream().mapToInt(Producto::getPrecioFinal).sum();
        agregarPedidoButton.setText("Agregar Pedido (" + productosPedido.size() + " productos, $" + total + ")");

        String nombres = productosPedido.stream()
                .map(Producto::getNombre)
                .collect(Collectors.joining("\n"));
        Utilidades.mostrarAlerta(Alert.AlertType.INFORMATION, "Productos en el pedido", nombres);
    }

    @FXML
    void onAgregarPedido(ActionEvent event)
    {
        Cliente cliente;

        try
        {
            cliente = buscarCliente(idClienteField.getText().trim());
        }
        catch (Exception e)
        {
            mostrarErrorCarga(e);
            return;
        }

        if (cliente == null || productosPedido.isEmpty())
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "No se pudo agregar el Pedido",
                    "Ingrese un cliente existente y agregue al menos un producto.");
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
                    cliente.getId(),
                    new ArrayList<>(productosPedido),
                    LocalDate.now(),
                    "Procesando"
            );

            pedidoDao.insertar(pedido);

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
        // Pendiente. La vista lo referencia, el boton esta deshabilitado.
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
        idField.clear();
        cargarPedidos();
    }
}