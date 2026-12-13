package cl.duoc.gamesfactoryfx.controller;

import cl.duoc.gamesfactoryfx.common.ProductoConstants;
import cl.duoc.gamesfactoryfx.common.Utilidades;
import cl.duoc.gamesfactoryfx.dao.plataforma.PlataformaDao;
import cl.duoc.gamesfactoryfx.dao.plataforma.PlataformaDaoMySql;
import cl.duoc.gamesfactoryfx.dao.productos.ProductoDao;
import cl.duoc.gamesfactoryfx.dao.productos.ProductoDaoMySql;
import cl.duoc.gamesfactoryfx.model.IPoseePlataforma;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;
import cl.duoc.gamesfactoryfx.model.productos.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ProductoController
{
    /**
     * Ruta de la vista actual.
     */
    private static final String RUTA = "/cl/duoc/gamesfactoryfx/view/producto/";


    @FXML
    private Button agregarProductoButton;

    @FXML
    private TableColumn<Producto, Boolean> colEspecial;

    @FXML
    private TableColumn<Producto, Integer> colId;

    @FXML
    private TableColumn<Producto, String> colNombre;

    @FXML
    private TableColumn<Producto, String> colAdicional;

    @FXML
    private TableColumn<Producto, Integer> colPrecio;

    @FXML
    private TableColumn<Producto, String> colSku;

    @FXML
    private TableColumn<Producto, Integer> colStock;

    @FXML
    private TableColumn<Producto, String> colTipo;

    @FXML
    private TableColumn<Producto, Boolean> colUsado;

    @FXML
    private Button eliminarProductoButton;

    @FXML
    private CheckBox especialCheck;

    @FXML
    private TextField idField;

    @FXML
    private Button modificarProductoButton;

    @FXML
    private TextField nombreField;

    @FXML
    private VBox plataformaBox;

    @FXML
    private TextField plataformaField;

    @FXML
    private TextField precioField;

    @FXML
    private TextField skuField;

    @FXML
    private TextField stockField;

    @FXML
    private TableView<Producto> tablaProductos;

    @FXML
    private ComboBox<String> tipoBox;

    @FXML
    private CheckBox usadoCheck;

    private Stage ventana;

    private final ProductoDao productoDao = new ProductoDaoMySql();
    private final PlataformaDao plataformaDao = new PlataformaDaoMySql();

    private final ObservableList<Producto> datos = FXCollections.observableArrayList();
    private final ArrayList<Plataforma> plataformas = new ArrayList<>();

    private Producto productoEnEdicion;

    @FXML
    public void initialize()
    {
        cargarPlataformas();

        // FORMULARIO
        if (tipoBox != null)
        {
            tipoBox.setItems(FXCollections.observableArrayList("Consola", "Juego", "Accesorio"));
        }

        // VISTA DE TABLA
        if (tablaProductos == null)
        {
            return;
        }

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoString"));
        colSku.setCellValueFactory(new PropertyValueFactory<>("sku"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioFinal"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colUsado.setCellValueFactory(new PropertyValueFactory<>("usado"));
        colEspecial.setCellValueFactory(new PropertyValueFactory<>("edicionEspecial"));
        colAdicional.setCellValueFactory(new PropertyValueFactory<>("informacionAdicional"));

        tablaProductos.setItems(datos);
        Utilidades.restringirFieldIntegerPos(idField);

        // Actualiza la seleccion en base al ID o Limpia la seleccion si el texto esta vacio.
        idField.textProperty().addListener((obs, oldv, newv) -> {
            if (newv != null && !newv.isEmpty())
            {
                // Selecciona un Cliente en base al ID ingresado
                seleccionarProducto(Integer.parseInt(newv));
            }
            else
            {
                // Limpia el formulario cuando el usuario limpia el campo de ID
                limpiarFormulario();
            }
        });

        // Actualiza la seleccion en base a el elemento seleccionado por el usuario.
        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, olds, news) -> {
            if (news != null) {
                seleccionarProducto(null);
            }
        });

        // Quita la seleccion al item actual al hacer click fuera de este en la tabla.
        tablaProductos.setRowFactory(tv -> {
            TableRow<Producto> fila = new TableRow<>();
            fila.setOnMouseClicked(event -> {
                if (fila.isEmpty())
                {
                    limpiarFormulario();
                }
            });
            return fila;
        });

        cargarProductos();
        limpiarFormulario();
    }

    private void cargarPlataformas()
    {
        try
        {
            List<Plataforma> plataformas = plataformaDao.listarTodos();
            if (plataformas != null)
            {
                this.plataformas.addAll(plataformas);
            }

            System.out.println(plataformas);
        }
        catch (Exception e)
        {
            // Si un valor en la base de datos es incorrecto
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar la base de datos: ", (e+"\n"+"\n Por favor, comuniquese con el administrador"));
        }
    }

    private void cargarProductos()
    {
        try
        {
            List<Producto> productos = productoDao.listarTodos();
            if (productos != null)
            {
                datos.setAll(productos);
            }
        }
        catch (Exception e)
        {
            // Si un valor en la base de datos es incorrecto
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar la base de datos: ", (e+"\n"+"\n Por favor, comuniquese con el administrador"));
        }

    }

    /**
     * Selecciona a un cliente en base a un ID, o la seleccion de la tabla.
     */
    void seleccionarProducto(Integer id)
    {
        Producto seleccionado = null;

        if (id == null)
        {
            seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        }
        else if (id > 0)
        {
            seleccionado = productoDao.buscarPorId(id);
        }

        // Si no se encontro a un cliente con ambos metodos, el cliente no existe.
        if (seleccionado == null)
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Producto no encontrado", "El Cliente ingresado no existe en la base de datos.");
            return;
        }

        tablaProductos.getSelectionModel().select(seleccionado);

        idField.setText(String.valueOf(seleccionado.getId()));

        /*rutField.setText(String.valueOf(seleccionado.getRut()));
        nombreField.setText(seleccionado.getNombre());
        correoField.setText(seleccionado.getCorreo());
        telefonoField.setText(String.valueOf(seleccionado.getTelefono()));
        direccionField.setText(seleccionado.getDireccion());

        agregarClienteButton.setDisable(true);*/

        modificarProductoButton.setDisable(false);
        eliminarProductoButton.setDisable(false);
    }

    @FXML
    void onAgregarProducto(ActionEvent event) {
        if (productoEnEdicion == null)
        {
            guardarProducto();
        }
        else
        {
            actualizarProducto();
        }
    }

    @FXML
    void onEliminarProducto(ActionEvent event) {
        eliminarProducto();
    }

    @FXML
    void onModificarProducto(ActionEvent event) {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado != null)
        {
            abrirFormulario(seleccionado);
        }
    }

    @FXML
    void onAgregarNuevoProducto(ActionEvent event) {
        abrirFormulario(null);
    }


    /**
     * Abre la ventana del formulario.
     * @param producto permite cargar un cliente para permitir la modificacion de este mismo.
     */
    private void abrirFormulario(Producto producto)
    {
        try
        {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA + "agregarProductoView.fxml"));
            Parent root = loader.load();

            ProductoController formulario = loader.getController();

            // Modificacion de cliente.
            if (producto != null)
            {
                formulario.cargarFormulario(producto);
            }

            Stage ventana = new Stage();
            formulario.ventana = ventana;

            ventana.setTitle(producto == null ? "Agregar Producto" : "Modificar Producto");
            ventana.setScene(new Scene(root));
            ventana.initOwner(tablaProductos.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.showAndWait();

            cargarProductos();
        }
        catch (IOException e)
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir el formulario", e.getMessage());
        }
    }

    private Integer getTipoFromString(String s)
    {
        Integer resultado = null;
        switch (s)
        {
            case "Consola":
                resultado = ProductoConstants.ID_TIPO_CONSOLA;
                break;
            case "Accesorio":
                resultado = ProductoConstants.ID_TIPO_ACCESORIO;
                break;
            case "Juego":
                resultado = ProductoConstants.ID_TIPO_JUEGO;
                break;
        }

        return resultado;
    }

    /**
     * Rellena el formulario con los datos del Cliente a modificar.
     */
    private void cargarFormulario(Producto producto)
    {
        agregarProductoButton.setText("Modificar Producto");
        productoEnEdicion = producto;

        nombreField.getText().trim();
        tipoBox.setDisable(true);
        precioField.getText().trim();
        stockField.getText().trim();

        nombreField.setText(producto.getNombre());
        tipoBox.setValue(producto.getTipoString());
        skuField.setText(producto.getSkuSufijo());
        precioField.setText(String.valueOf(producto.getPrecioBase()));
        stockField.setText(String.valueOf(producto.getStock()));
        usadoCheck.setSelected(producto.getUsado());
        especialCheck.setSelected(producto.getEdicionEspecial());

        // CAMBIAR POR UN COMBOBOX
        if (producto instanceof IPoseePlataforma p)
        {
            plataformaField.setText(p.getPlataforma().getNombre());
        }
    }


    @FXML
    private void guardarProducto()
    {
        Producto producto = null;

        try
        {
            Integer tipo = getTipoFromString(tipoBox.getValue().toString());
            Integer stock = Integer.parseInt(stockField.getText().trim());

            producto = switch (tipo)
            {
                case ProductoConstants.ID_TIPO_CONSOLA -> new Consola(
                        null,
                        nombreField.getText().trim(),
                        skuField.getText().trim(),
                        Integer.parseInt(precioField.getText().trim()),
                        stock,
                        usadoCheck.isSelected(),
                        especialCheck.isSelected()
                );
                case ProductoConstants.ID_TIPO_JUEGO -> new Juego(
                        null,
                        nombreField.getText().trim(),
                        skuField.getText().trim(),
                        Integer.parseInt(precioField.getText().trim()),
                        stock,
                        usadoCheck.isSelected(),
                        especialCheck.isSelected(),
                        Plataforma.get(plataformaField.getText().trim(), plataformas)
                );
                case ProductoConstants.ID_TIPO_ACCESORIO -> new Accesorio(
                        null,
                        nombreField.getText().trim(),
                        skuField.getText().trim(),
                        Integer.parseInt(precioField.getText().trim()),
                        stock,
                        usadoCheck.isSelected(),
                        especialCheck.isSelected(),
                        Plataforma.get(plataformaField.getText().trim(), plataformas)
                );
                default -> null;
            };

            if (producto instanceof IPoseePlataforma p && p.getPlataforma() == null)
            {
                throw new IllegalArgumentException("Plataforma no encontrada");
            }

            if (!productoDao.getConectado())
            {
                Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
                return;
            }

            // Agrega el mismo producto con su SKU correspondiente segun su stock.
            for (int i = 0; i <= stock; i++)
            {
                productoDao.insertar(producto);
            }

            cargarProductos();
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
    private void actualizarProducto()
    {
        final Integer ID = productoEnEdicion.getId();

        Producto producto = null;

        try
        {
            Integer tipo = getTipoFromString(tipoBox.getValue().toString());

            producto = switch (tipo)
            {
                case ProductoConstants.ID_TIPO_CONSOLA -> new Consola(
                        ID,
                        nombreField.getText().trim(),
                        skuField.getText().trim(),
                        Integer.parseInt(precioField.getText().trim()),
                        Integer.parseInt(stockField.getText().trim()),
                        usadoCheck.isSelected(),
                        especialCheck.isSelected()
                );
                case ProductoConstants.ID_TIPO_JUEGO -> new Juego(
                        ID,
                        nombreField.getText().trim(),
                        skuField.getText().trim(),
                        Integer.parseInt(precioField.getText().trim()),
                        Integer.parseInt(stockField.getText().trim()),
                        usadoCheck.isSelected(),
                        especialCheck.isSelected(),
                        Plataforma.get(plataformaField.getText().trim(), plataformas)
                );
                case ProductoConstants.ID_TIPO_ACCESORIO -> new Accesorio(
                        ID,
                        nombreField.getText().trim(),
                        skuField.getText().trim(),
                        Integer.parseInt(precioField.getText().trim()),
                        Integer.parseInt(stockField.getText().trim()),
                        usadoCheck.isSelected(),
                        especialCheck.isSelected(),
                        Plataforma.get(plataformaField.getText().trim(), plataformas)
                );
                default -> null;
            };

            if (producto instanceof IPoseePlataforma p && p.getPlataforma() == null)
            {
                throw new IllegalArgumentException("Plataforma no encontrada");
            }

            if (!productoDao.getConectado())
            {
                Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
                return;
            }

            productoDao.actualizar(producto);

            cargarProductos();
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
    private void eliminarProducto()
    {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();

        if (seleccionado == null)
        {
            final Integer id = Integer.parseInt(idField.getText());
            seleccionado = datos.get(id);
        }

        if (seleccionado == null)
        {
            return;
        }

        productoDao.eliminar(seleccionado.getId());
        if (!productoDao.getConectado())
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
            return;
        }

        cargarProductos();
        limpiarFormulario();
    }

    private void limpiarFormulario()
    {
        // La instancia es parte de la ventana del formulario y no contiene los items a limpiar.
        if (tablaProductos == null)
        {
            return;
        }

        tablaProductos.getSelectionModel().clearSelection();

        modificarProductoButton.setDisable(true);
        eliminarProductoButton.setDisable(true);

        idField.clear();
    }

}