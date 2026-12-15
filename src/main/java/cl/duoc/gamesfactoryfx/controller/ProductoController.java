package cl.duoc.gamesfactoryfx.controller;

import cl.duoc.gamesfactoryfx.common.ProductoConstants;
import cl.duoc.gamesfactoryfx.common.Utilidades;
import cl.duoc.gamesfactoryfx.dao.VistaException;
import cl.duoc.gamesfactoryfx.dao.plataforma.PlataformaDaoMySql;
import cl.duoc.gamesfactoryfx.dao.productos.ProductoDaoMySql;
import cl.duoc.gamesfactoryfx.repository.MySqlPlataformaRepository;
import cl.duoc.gamesfactoryfx.repository.MySqlProductoRepository;
import cl.duoc.gamesfactoryfx.repository.PlataformaRepository;
import cl.duoc.gamesfactoryfx.repository.ProductoRepository;
import cl.duoc.gamesfactoryfx.model.IPoseePlataforma;
import cl.duoc.gamesfactoryfx.model.productos.*;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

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
    private TableColumn<Producto, String> colEstado;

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
    private ComboBox<String> plataformaBox;

    @FXML
    private TextField precioField;

    @FXML
    private TextField skuField;

    @FXML
    private TextField buscarField;

    @FXML
    private TextField skuSeleccionField;

    @FXML
    private TextField stockField;

    @FXML
    private TableView<Producto> tablaProductos;

    @FXML
    private ComboBox<String> tipoBox;

    @FXML
    private CheckBox usadoCheck;

    @FXML
    private Label errorLabel;

    private Stage ventana;

    // El controlador consume SOLO los Repositories (capa que centraliza el
    // acceso a datos). Las implementaciones concretas de los DAO se inyectan
    // aqui, de modo que la logica no depende de como se guardan los datos.
    private final ProductoRepository productoDao = new MySqlProductoRepository(new ProductoDaoMySql());
    private final PlataformaRepository plataformaDao = new MySqlPlataformaRepository(new PlataformaDaoMySql());

    private final ObservableList<Producto> datos = FXCollections.observableArrayList();
    private final ArrayList<Plataforma> plataformas = new ArrayList<>();
    private FilteredList<Producto> productosFiltrados;

    private Producto productoEnEdicion;
    private ProductoSample productoSample;

    @FXML
    public void initialize() throws VistaException
    {
        cargarPlataformas();

        // FORMULARIO
        if (tipoBox != null)
        {
            iniciarFormulario();
        }

        // VISTA DE TABLA
        if (tablaProductos != null)
        {
            iniciarTabla();
        }
    }

    private void iniciarFormulario()
    {
        // Tipos disponibles
        tipoBox.setItems(FXCollections.observableArrayList("Consola", "Juego", "Accesorio"));

        // Plataformas disponibles
        ArrayList<String> stringPlataforma = new ArrayList<>();
        for (Plataforma plataforma : plataformas)
        {
            stringPlataforma.add(plataforma.getNombre());
        }
        plataformaBox.setItems(FXCollections.observableArrayList(stringPlataforma));
        plataformaBox.setDisable(true);

        // Solo permitir activar la plataforma si se selecciona un producto que la contenga.
        tipoBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean tienePlataforma = "Juego".equals(newVal) || "Accesorio".equals(newVal);
            plataformaBox.setDisable(!tienePlataforma);

            if (tienePlataforma) {
                plataformaBox.getSelectionModel().clearSelection();
            }
        });

        inicializarValidacion();
    }

    private void iniciarTabla() throws VistaException
    {
        if (!productoDao.getConectado())
        {
            throw new VistaException("Error al cargar la vista, retornando al menu principal.");
        }

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoString"));
        colSku.setCellValueFactory(new PropertyValueFactory<>("sku"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioFinal"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colUsado.setCellValueFactory(new PropertyValueFactory<>("usado"));
        colEspecial.setCellValueFactory(new PropertyValueFactory<>("edicionEspecial"));
        colAdicional.setCellValueFactory(new PropertyValueFactory<>("informacionAdicional"));

        // La tabla se respalda por una coleccion observable (datos) y un
        // filtro que se recalcula con cada cambio del campo de busqueda,
        // asi la vista se actualiza en tiempo real sin boton de confirmar.
        productosFiltrados = new FilteredList<>(datos, p -> true);
        tablaProductos.setItems(productosFiltrados);
        Utilidades.restringirFieldIntegerPos(idField);

        // Filtro dinamico
        buscarField.textProperty().addListener((obs, oldv, newv) ->
        {
            final String criterio = (newv == null ? "" : newv).trim().toLowerCase();
            productosFiltrados.setPredicate(p ->
                    criterio.isEmpty() || p.getNombre().toLowerCase().contains(criterio)
                            || p.getSku().toLowerCase().contains(criterio)
                            || p.getTipoString().toLowerCase().contains(criterio)
                            || p.getEstado().toLowerCase().contains(criterio));
        });

        ObservableList<Producto> seleccion = tablaProductos.getSelectionModel().getSelectedItems();
        tablaProductos.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        eliminarProductoButton.disableProperty().bind(Bindings.isEmpty(seleccion));
        modificarProductoButton.disableProperty().bind(Bindings.size(seleccion).isNotEqualTo(1));

        // Selecciona el producto por su ID.
        idField.textProperty().addListener((obs, oldv, newv) -> {
            if (idField.isFocused())
            {
                seleccionarProductos(p -> String.valueOf(p.getId()).equals(newv));
            }
        });

        // Llena la casilla del ID por el producto seleccionado.
        seleccion.addListener((ListChangeListener<Producto>) cambio -> {
            if (!idField.isFocused())
            {
                boolean unico = seleccion.size() == 1 && seleccion.get(0) != null;
                idField.setText(unico ? String.valueOf(seleccion.get(0).getId()) : "");
            }
        });

        // Selecciona y filtra productos por su SKU.
        skuSeleccionField.textProperty().addListener((obs, oldv, newv) -> {
            if (skuSeleccionField.isFocused())
            {
                List<String> skus = List.of(newv.toUpperCase().split("[,\\s]+"));
                seleccionarProductos(p -> skus.contains(p.getSku().toUpperCase()));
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
            productoDao.actualizarEstados();
            List<Producto> productos = productoDao.listarTodos();
            if (productos != null)
            {
                productos.forEach(p -> p.calcularStock(productos));
                datos.setAll(productos);
            }
        }
        catch (Exception e)
        {
            // Si un valor en la base de datos es incorrecto
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar la base de datos: ", (e+"\n"+"\n Por favor, comuniquese con el administrador"));
        }

    }

    private void seleccionarProductos(Predicate<Producto> criterio)
    {
        tablaProductos.getSelectionModel().clearSelection();
        datos.stream().filter(criterio).forEach(p -> tablaProductos.getSelectionModel().select(p));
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
        List<Producto> seleccionados = tablaProductos.getSelectionModel().getSelectedItems();
        if (seleccionados.size() == 1)
        {
            abrirFormulario(seleccionados.get(0));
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

            // Modificacion de producto.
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
        stockField.setDisable(true);
        usadoCheck.setSelected(producto.getUsado());
        especialCheck.setSelected(producto.getEdicionEspecial());

        // CAMBIAR POR UN COMBOBOX
        if (producto instanceof IPoseePlataforma p)
        {
            plataformaBox.setValue(p.getPlataforma().getNombre());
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
            if (stock < 1)
            {
                throw new IllegalArgumentException("El stock debe ser al menos 1.");
            }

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
                        Plataforma.get(plataformaBox.getValue().toString(), plataformas)
                );
                case ProductoConstants.ID_TIPO_ACCESORIO -> new Accesorio(
                        null,
                        nombreField.getText().trim(),
                        skuField.getText().trim(),
                        Integer.parseInt(precioField.getText().trim()),
                        stock,
                        usadoCheck.isSelected(),
                        especialCheck.isSelected(),
                        Plataforma.get(plataformaBox.getValue().toString(), plataformas)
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
            for (int i = 0; i < stock; i++)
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
                        Plataforma.get(plataformaBox.getValue().toString(), plataformas)
                );
                case ProductoConstants.ID_TIPO_ACCESORIO -> new Accesorio(
                        ID,
                        nombreField.getText().trim(),
                        skuField.getText().trim(),
                        Integer.parseInt(precioField.getText().trim()),
                        Integer.parseInt(stockField.getText().trim()),
                        usadoCheck.isSelected(),
                        especialCheck.isSelected(),
                        Plataforma.get(plataformaBox.getValue().toString(), plataformas)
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

            producto.setEstado(productoEnEdicion.getEstado());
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
        List<Producto> seleccionados = new ArrayList<>(tablaProductos.getSelectionModel().getSelectedItems());
        seleccionados.removeIf(Objects::isNull);
        boolean enPedido = seleccionados.removeIf(p -> !p.getEstado().equals("Disponible"));
        seleccionados.forEach(p -> productoDao.eliminar(p.getId()));

        if (!productoDao.getConectado())
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios.");
            return;
        }

        cargarProductos();
        limpiarFormulario();

        if (enPedido)
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "No se pudo eliminar", "No se puede eliminar un producto que esta en un pedido");
        }
    }

    private void limpiarFormulario()
    {
        // La instancia es parte de la ventana del formulario y no contiene los items a limpiar.
        if (tablaProductos == null)
        {
            return;
        }

        tablaProductos.getSelectionModel().clearSelection();

        buscarField.clear();
        idField.clear();
        skuSeleccionField.clear();
    }

    /**
     * Comprueba la validez de campos en tiempo real utilizando una instancia del objeto para comprobacion.
     */
    private void inicializarValidacion()
    {
        productoSample = new ProductoSample();
        errorLabel.setText("");

        Utilidades.validarCampo(nombreField, errorLabel, t -> productoSample.setNombre(t));
        Utilidades.validarCampo(skuField, errorLabel, t -> productoSample.setSku(t));
        Utilidades.validarCampo(stockField, errorLabel, t -> productoSample.setStock(Integer.parseInt(t)));
        Utilidades.validarCampo(precioField, errorLabel, t -> productoSample.setPrecioBase(Integer.parseInt(t)));
    }
}