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

public class ProductoController // la clase que mueve la vista
{
    /**
     * Ruta de la vista actual.
     */
    private static final String RUTA = "/cl/duoc/gamesfactoryfx/view/producto/"; // donde estan las vistas


    @FXML
    private Button agregarProductoButton; // el boton de agregar

    @FXML
    private TableColumn<Producto, Boolean> colEspecial; // la columna de edicion especial

    @FXML
    private TableColumn<Producto, String> colEstado; // la columna del estado

    @FXML
    private TableColumn<Producto, Integer> colId; // la columna del id

    @FXML
    private TableColumn<Producto, String> colNombre; // la columna del nombre

    @FXML
    private TableColumn<Producto, String> colAdicional; // la columna extra

    @FXML
    private TableColumn<Producto, Integer> colPrecio; // la columna del precio

    @FXML
    private TableColumn<Producto, String> colSku; // la columna del sku

    @FXML
    private TableColumn<Producto, Integer> colStock; // la columna del stock

    @FXML
    private TableColumn<Producto, String> colTipo; // la columna del tipo

    @FXML
    private TableColumn<Producto, Boolean> colUsado; // la columna de usado

    @FXML
    private Button eliminarProductoButton; // el boton de borrar

    @FXML
    private CheckBox especialCheck; // la casilla de especial

    @FXML
    private TextField idField; // el campo del id

    @FXML
    private Button modificarProductoButton; // el boton de modificar

    @FXML
    private TextField nombreField; // el campo del nombre

    @FXML
    private ComboBox<String> plataformaBox; // el menu de plataforma

    @FXML
    private TextField precioField; // el campo del precio

    @FXML
    private TextField skuField; // el campo del sku

    @FXML
    private TextField buscarField; // el campo de busqueda

    @FXML
    private TextField skuSeleccionField; // el campo de skus a buscar

    @FXML
    private TextField stockField; // el campo del stock

    @FXML
    private TableView<Producto> tablaProductos; // la tabla de productos

    @FXML
    private ComboBox<String> tipoBox; // el menu de tipo

    @FXML
    private CheckBox usadoCheck; // la casilla de usado

    @FXML
    private Label errorLabel; // donde sale el error

    private Stage ventana; // la ventana del formulario

    // El controlador consume SOLO los Repositories (capa que centraliza el
    // acceso a datos). Las implementaciones concretas de los DAO se inyectan
    // aqui, de modo que la logica no depende de como se guardan los datos.
    private final ProductoRepository productoDao = new MySqlProductoRepository(new ProductoDaoMySql()); // el repo para los productos
    private final PlataformaRepository plataformaDao = new MySqlPlataformaRepository(new PlataformaDaoMySql()); // el repo para las plataformas

    private final ObservableList<Producto> datos = FXCollections.observableArrayList(); // la lista vacia que se va llenando
    private final ArrayList<Plataforma> plataformas = new ArrayList<>(); // donde se guardan las plataformas
    private FilteredList<Producto> productosFiltrados; // la lista ya filtrada

    private Producto productoEnEdicion; // producto que se esta editando
    private ProductoSample productoSample; // producto de pruebas

    @FXML
    public void initialize() throws VistaException
    {
        cargarPlataformas(); // trae las plataformas

        // FORMULARIO
        if (tipoBox != null) // si hay menu de tipo
        {
            iniciarFormulario(); // arma el formulario
        }

        // VISTA DE TABLA
        if (tablaProductos != null) // si hay tabla
        {
            iniciarTabla(); // arma la tabla
        }
    }

    private void iniciarFormulario() // pone el formulario listo
    {
        // Tipos disponibles
        tipoBox.setItems(FXCollections.observableArrayList("Consola", "Juego", "Accesorio")); // los tipos a elegir

        // Plataformas disponibles
        ArrayList<String> stringPlataforma = new ArrayList<>(); // lista de nombres
        for (Plataforma plataforma : plataformas) // por cada plataforma
        {
            stringPlataforma.add(plataforma.getNombre()); // agrega el nombre
        }
        plataformaBox.setItems(FXCollections.observableArrayList(stringPlataforma)); // llena el menu
        plataformaBox.setDisable(true); // desactivado al inicio

        // Solo permitir activar la plataforma si se selecciona un producto que la contenga.
        tipoBox.valueProperty().addListener((obs, oldVal, newVal) -> { // cuando cambia el tipo
            boolean tienePlataforma = "Juego".equals(newVal) || "Accesorio".equals(newVal); // solo estos la traen
            plataformaBox.setDisable(!tienePlataforma); // la habilita o no

            if (tienePlataforma) { // si la tiene
                plataformaBox.getSelectionModel().clearSelection(); // borra lo elegido
            }
        });

        inicializarValidacion(); // arranca la validacion
    }

    private void iniciarTabla() throws VistaException // arma la tabla
    {
        if (!productoDao.getConectado()) // si no hay base
        {
            throw new VistaException("Error al cargar la vista, retornando al menu principal."); // sale de la vista
        }

        colId.setCellValueFactory(new PropertyValueFactory<>("id")); // columna id
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoString")); //  columna tipo
        colSku.setCellValueFactory(new PropertyValueFactory<>("sku")); // columna sku
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre")); // columna nombre
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioFinal")); // columna precio
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock")); // columna stock
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado")); // columna estado
        colUsado.setCellValueFactory(new PropertyValueFactory<>("usado")); // columna usado
        colEspecial.setCellValueFactory(new PropertyValueFactory<>("edicionEspecial")); // columna especial
        colAdicional.setCellValueFactory(new PropertyValueFactory<>("informacionAdicional")); // columna extra

        // La tabla se respalda por una coleccion observable (datos) y un
        // filtro que se recalcula con cada cambio del campo de busqueda,
        // asi la vista se actualiza en tiempo real sin boton de confirmar.
        productosFiltrados = new FilteredList<>(datos, p -> true); // la lista filtrada
        tablaProductos.setItems(productosFiltrados); // la muestra en la tabla
        Utilidades.restringirFieldIntegerPos(idField); // solo numeros positivos

        // Filtro dinamico
        buscarField.textProperty().addListener((obs, oldv, newv) -> // al escribir en la busqueda
        {
            final String criterio = (newv == null ? "" : newv).trim().toLowerCase(); // el texto a buscar
            productosFiltrados.setPredicate(p -> // filtra la lista
                    criterio.isEmpty() || p.getNombre().toLowerCase().contains(criterio) // si no hay texto o busca en nombre
                            || p.getSku().toLowerCase().contains(criterio) // o en el sku
                            || p.getTipoString().toLowerCase().contains(criterio) // o en el tipo
                            || p.getEstado().toLowerCase().contains(criterio)); // o en el estado
        });

        ObservableList<Producto> seleccion = tablaProductos.getSelectionModel().getSelectedItems(); // los que estan marcados
        tablaProductos.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE); // varios a la vez
        eliminarProductoButton.disableProperty().bind(Bindings.isEmpty(seleccion)); // habilita borrar si hay
        modificarProductoButton.disableProperty().bind(Bindings.size(seleccion).isNotEqualTo(1)); // modifica solo con uno

        // Selecciona el producto por su ID.
        idField.textProperty().addListener((obs, oldv, newv) -> { // al escribir el id
            if (idField.isFocused()) // solo si el foco esta ahi
            {
                seleccionarProductos(p -> String.valueOf(p.getId()).equals(newv)); // los marca
            }
        });

        // Llena la casilla del ID por el producto seleccionado.
        seleccion.addListener((ListChangeListener<Producto>) cambio -> { // cuando cambia la marca
            if (!idField.isFocused()) // si el foco no esta en el id
            {
                boolean unico = seleccion.size() == 1 && seleccion.get(0) != null; // uno solo marcado
                idField.setText(unico ? String.valueOf(seleccion.get(0).getId()) : ""); // lo escribe
            }
        });

        // Selecciona y filtra productos por su SKU.
        skuSeleccionField.textProperty().addListener((obs, oldv, newv) -> { // al escribir skus
            if (skuSeleccionField.isFocused()) // si el foco esta ahi
            {
                List<String> skus = List.of(newv.toUpperCase().split("[,\\s]+")); // los divide
                seleccionarProductos(p -> skus.contains(p.getSku().toUpperCase())); // los marca
            }
        });


        // Quita la seleccion al item actual al hacer click fuera de este en la tabla.
        tablaProductos.setRowFactory(tv -> { // por cada fila
            TableRow<Producto> fila = new TableRow<>(); // la fila nueva
            fila.setOnMouseClicked(event -> { // al hacer click
                if (fila.isEmpty()) // si la fila esta vacia
                {
                    limpiarFormulario();
                }
            });
            return fila; // la devuelve
        });

        cargarProductos(); // trae los productos
        limpiarFormulario(); // deja el formulario limpio
    }

    private void cargarPlataformas() // trae todas las plataformas
    {
        try
        {
            List<Plataforma> plataformas = plataformaDao.listarTodos(); // la lista
            if (plataformas != null) // si hay lista
            {
                this.plataformas.addAll(plataformas); // las guarda
            }
        }
        catch (Exception e) // si algo falla
        {
            // Si un valor en la base de datos es incorrecto
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar la base de datos: ", (e+"\n"+"\n Por favor, comuniquese con el administrador")); // lo muestra
        }
    }

    private void cargarProductos() // trae todos los productos
    {
        try
        {
            productoDao.actualizarEstados(); // refresca los estados
            List<Producto> productos = productoDao.listarTodos(); // la lista
            if (productos != null) // si hay lista
            {
                productos.forEach(p -> p.calcularStock(productos)); // suma el stock
                datos.setAll(productos); // llena la lista
            }
        }
        catch (Exception e) // si algo falla
        {
            // Si un valor en la base de datos es incorrecto
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar la base de datos: ", (e+"\n"+"\n Por favor, comuniquese con el administrador")); // lo muestra
        }

    }

    private void seleccionarProductos(Predicate<Producto> criterio) // marca los que cumplen
    {
        tablaProductos.getSelectionModel().clearSelection(); // borra la marca
        datos.stream().filter(criterio).forEach(p -> tablaProductos.getSelectionModel().select(p)); // los marca
    }

    @FXML
    void onAgregarProducto(ActionEvent event) { // el boton de agregar
        if (productoEnEdicion == null) // si no hay en edicion
        {
            guardarProducto(); // lo guarda
        }
        else // si ya habia uno
        {
            actualizarProducto(); // lo actualiza
        }
    }

    @FXML
    void onEliminarProducto(ActionEvent event) { // el boton de borrar
        eliminarProducto(); // lo borra
    }

    @FXML
    void onModificarProducto(ActionEvent event) { // el boton de modificar
        List<Producto> seleccionados = tablaProductos.getSelectionModel().getSelectedItems(); // los marcados
        if (seleccionados.size() == 1) // si es uno
        {
            abrirFormulario(seleccionados.get(0)); // abre el formulario
        }
    }

    @FXML
    void onAgregarNuevoProducto(ActionEvent event) { // agregar un nuevo
        abrirFormulario(null); // sin edicion
    }


    /**
     * Abre la ventana del formulario.
     * @param producto permite cargar un cliente para permitir la modificacion de este mismo.
     */
    private void abrirFormulario(Producto producto) // abre la ventana del formulario
    {
        try
        {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA + "agregarProductoView.fxml")); // carga la vista
            Parent root = loader.load(); // el arbol

            ProductoController formulario = loader.getController(); // su controlador

            // Modificacion de producto.
            if (producto != null) // si hay producto
            {
                formulario.cargarFormulario(producto); // lo llena
            }

            Stage ventana = new Stage(); // la ventana nueva
            formulario.ventana = ventana; // le pone la ventana

            ventana.setTitle(producto == null ? "Agregar Producto" : "Modificar Producto"); // el titulo
            ventana.setScene(new Scene(root)); // la escena
            ventana.initOwner(tablaProductos.getScene().getWindow()); // el dueño
            ventana.initModality(Modality.WINDOW_MODAL); // bloquea la principal
            ventana.showAndWait(); // la muestra

            cargarProductos(); // refresca la lista
        }
        catch (IOException e) // si no se pudo leer
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir el formulario", e.getMessage()); // lo muestra
        }
    }

    private Integer getTipoFromString(String s) // cambia el texto al tipo
    {
        Integer resultado = null; // nada al inicio
        switch (s) // por el texto
        {
            case "Consola": // consola
                resultado = ProductoConstants.ID_TIPO_CONSOLA; // su id
                break;
            case "Accesorio": // accesorio
                resultado = ProductoConstants.ID_TIPO_ACCESORIO; // su id
                break;
            case "Juego": // juego
                resultado = ProductoConstants.ID_TIPO_JUEGO; // su id
                break;
        }

        return resultado; // lo devuelve
    }

    /**
     * Rellena el formulario con los datos del Cliente a modificar.
     */
    private void cargarFormulario(Producto producto) // llena el formulario
    {
        agregarProductoButton.setText("Modificar Producto"); // cambia el boton
        productoEnEdicion = producto; // lo guarda

        nombreField.getText().trim(); // solo se ve
        tipoBox.setDisable(true); // no se cambia el tipo
        precioField.getText().trim(); // solo se ve
        stockField.getText().trim(); // solo se ve

        nombreField.setText(producto.getNombre()); // el nombre
        tipoBox.setValue(producto.getTipoString()); // el tipo
        skuField.setText(producto.getSkuSufijo()); // el sku
        precioField.setText(String.valueOf(producto.getPrecioBase())); // el precio
        stockField.setText(String.valueOf(producto.getStock())); // el stock
        stockField.setDisable(true); // no se cambia el stock
        usadoCheck.setSelected(producto.getUsado()); // si esta usado
        especialCheck.setSelected(producto.getEdicionEspecial()); // si es especial

        // CAMBIAR POR UN COMBOBOX
        if (producto instanceof IPoseePlataforma p) // si tiene plataforma
        {
            plataformaBox.setValue(p.getPlataforma().getNombre()); // la plataforma
        }
    }


    @FXML
    private void guardarProducto() // guarda un producto nuevo
    {
        Producto producto = null; // el que se va a guardar

        try
        {
            Integer tipo = getTipoFromString(tipoBox.getValue().toString()); // el tipo
            Integer stock = Integer.parseInt(stockField.getText().trim()); // el stock
            if (stock < 1) // si es muy poco
            {
                throw new IllegalArgumentException("El stock debe ser al menos 1."); // avisa
            }

            producto = switch (tipo) // arma el producto
            {
                case ProductoConstants.ID_TIPO_CONSOLA -> new Consola( // si es consola
                        null, // el id falta, es nuevo
                        nombreField.getText().trim(), // el nombre
                        skuField.getText().trim(), // el sku
                        Integer.parseInt(precioField.getText().trim()), // el precio
                        stock, // el stock
                        usadoCheck.isSelected(), // si esta usado
                        especialCheck.isSelected() // si es especial
                );
                case ProductoConstants.ID_TIPO_JUEGO -> new Juego( // si es juego
                        null, // el id falta, es nuevo
                        nombreField.getText().trim(), // el nombre
                        skuField.getText().trim(), // el sku
                        Integer.parseInt(precioField.getText().trim()), // el precio
                        stock, // el stock
                        usadoCheck.isSelected(), // si esta usado
                        especialCheck.isSelected(), // si es especial
                        Plataforma.get(plataformaBox.getValue().toString(), plataformas) // la plataforma
                );
                case ProductoConstants.ID_TIPO_ACCESORIO -> new Accesorio( // si es accesorio
                        null, // el id falta, es nuevo
                        nombreField.getText().trim(), // el nombre
                        skuField.getText().trim(), // el sku
                        Integer.parseInt(precioField.getText().trim()), // el precio
                        stock, // el stock
                        usadoCheck.isSelected(), // si esta usado
                        especialCheck.isSelected(), // si es especial
                        Plataforma.get(plataformaBox.getValue().toString(), plataformas) // la plataforma
                );
                default -> null; // si no, nada
            };

            if (producto instanceof IPoseePlataforma p && p.getPlataforma() == null) // si le falta plataforma
            {
                throw new IllegalArgumentException("Plataforma no encontrada"); // avisa
            }

            if (!productoDao.getConectado()) // si no hay base
            {
                Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios."); // lo muestra
                return;
            }

            // Agrega el mismo producto con su SKU correspondiente segun su stock.
            for (int i = 0; i < stock; i++) // por cada stock
            {
                productoDao.insertar(producto); // lo guarda
            }

            cargarProductos(); // refresca
            limpiarFormulario(); // deja limpio

            if (ventana != null) { // si hay ventana
                ventana.close(); // la cierra
            }
        }
        catch (IllegalArgumentException e) // si el dato no calza
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "No se pudo agregar Cliente", e.getMessage()); // lo muestra
        }
    }

    @FXML
    private void actualizarProducto() // actualiza el que esta en edicion
    {
        final Integer ID = productoEnEdicion.getId(); // su id

        Producto producto = null; // el que se va a guardar

        try
        {
            Integer tipo = getTipoFromString(tipoBox.getValue().toString()); // el tipo

            producto = switch (tipo) // arma el producto
            {
                case ProductoConstants.ID_TIPO_CONSOLA -> new Consola( // si es consola
                        ID, // su id
                        nombreField.getText().trim(), // el nombre
                        skuField.getText().trim(), // el sku
                        Integer.parseInt(precioField.getText().trim()), // el precio
                        Integer.parseInt(stockField.getText().trim()), // el stock
                        usadoCheck.isSelected(), // si esta usado
                        especialCheck.isSelected() // si es especial
                );
                case ProductoConstants.ID_TIPO_JUEGO -> new Juego( // si es juego
                        ID, // su id
                        nombreField.getText().trim(), // el nombre
                        skuField.getText().trim(), // el sku
                        Integer.parseInt(precioField.getText().trim()), // el precio
                        Integer.parseInt(stockField.getText().trim()), // el stock
                        usadoCheck.isSelected(), // si esta usado
                        especialCheck.isSelected(), // si es especial
                        Plataforma.get(plataformaBox.getValue().toString(), plataformas) // la plataforma
                );
                case ProductoConstants.ID_TIPO_ACCESORIO -> new Accesorio( // si es accesorio
                        ID, // su id
                        nombreField.getText().trim(), // el nombre
                        skuField.getText().trim(), // el sku
                        Integer.parseInt(precioField.getText().trim()), // el precio
                        Integer.parseInt(stockField.getText().trim()), // el stock
                        usadoCheck.isSelected(), // si esta usado
                        especialCheck.isSelected(), // si es especial
                        Plataforma.get(plataformaBox.getValue().toString(), plataformas) // la plataforma
                );
                default -> null; // si no, nada
            };

            if (producto instanceof IPoseePlataforma p && p.getPlataforma() == null) // si le falta plataforma
            {
                throw new IllegalArgumentException("Plataforma no encontrada"); // avisa
            }

            if (!productoDao.getConectado()) // si no hay base
            {
                Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios."); // lo muestra
                return;
            }

            producto.setEstado(productoEnEdicion.getEstado()); // guarda el estado
            productoDao.actualizar(producto); // lo guarda

            cargarProductos(); // refresca
            limpiarFormulario(); // deja limpio

            if (ventana != null) { // si hay ventana
                ventana.close(); // la cierra
            }
        }
        catch (IllegalArgumentException e) // si el dato no calza
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Error al actualizar Cliente", e.getMessage()); // lo muestra
        }
    }

    /**
     * Elimina a un cliente en base a su ID o a la seleccion.
     */
    @FXML
    private void eliminarProducto() // borra los marcados
    {
        List<Producto> seleccionados = new ArrayList<>(tablaProductos.getSelectionModel().getSelectedItems()); // los marcados
        seleccionados.removeIf(Objects::isNull); // saca los vacios
        boolean enPedido = seleccionados.removeIf(p -> !p.getEstado().equals("Disponible")); // deja solo los disponibles
        seleccionados.forEach(p -> productoDao.eliminar(p.getId())); // los borra

        if (!productoDao.getConectado()) // si no hay base
        {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error en la conexion con la Base de Datos", "Error de conexion, no se pudieron guardar los cambios."); // lo muestra
            return;
        }

        cargarProductos(); // refresca
        limpiarFormulario(); // deja limpio

        if (enPedido) // si habia en pedido
        {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "No se pudo eliminar", "No se puede eliminar un producto que esta en un pedido"); // lo muestra
        }
    }

    private void limpiarFormulario() // deja el formulario limpio
    {
        // La instancia es parte de la ventana del formulario y no contiene los items a limpiar.
        if (tablaProductos == null) // si no hay tabla
        {
            return;
        }

        tablaProductos.getSelectionModel().clearSelection(); // desmarca

        buscarField.clear(); // limpia la busqueda
        idField.clear(); // limpia el id
        skuSeleccionField.clear(); // limpia los skus
    }

    /**
     * Comprueba la validez de campos en tiempo real utilizando una instancia del objeto para comprobacion.
     */
    private void inicializarValidacion() // arranca la validacion
    {
        productoSample = new ProductoSample(); // el de pruebas
        errorLabel.setText(""); // limpia el error

        Utilidades.validarCampo(nombreField, errorLabel, t -> productoSample.setNombre(t)); // valida el nombre
        Utilidades.validarCampo(skuField, errorLabel, t -> productoSample.setSku(t)); // valida el sku
        Utilidades.validarCampo(stockField, errorLabel, t -> productoSample.setStock(Integer.parseInt(t))); // valida el stock
        Utilidades.validarCampo(precioField, errorLabel, t -> productoSample.setPrecioBase(Integer.parseInt(t))); // valida el precio
    }
}
