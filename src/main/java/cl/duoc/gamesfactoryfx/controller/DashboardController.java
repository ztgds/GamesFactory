package cl.duoc.gamesfactoryfx.controller;

import cl.duoc.gamesfactoryfx.common.Utilidades;
import cl.duoc.gamesfactoryfx.dao.VistaException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

// El controlador del tablero, se encarga de cambiar la pantalla que se muestra
public class DashboardController {
    /**
     * La ruta de las vistas
     */
    private static final String RUTA_VISTAS = "/cl/duoc/gamesfactoryfx/view/"; // ruta de los FXML (vistas)

    /**
     * Botones del menu lateral
     */
    @FXML private Button clientesButton; // el boton de clientes
    @FXML private Button pedidosButton; // el boton de pedidos
    @FXML private Button productosButton; // el boton de productos

    /**
     * Contenedor donde se muestran las distintas pantallas
     */
    @FXML private VBox vboxVista; // la caja del lado derecho

    /**
     * Lista para guardar los botones del menu
     */
    private ArrayList<Button> botonesMenu = new ArrayList<>(); // los tres botones para controlar su aspecto

    /**
     * Guarda los botones de la lista
     */
    @FXML
    public void initialize() { // JavaFX llama aqui cuando lista la vista
        botonesMenu.addAll(List.of(pedidosButton, clientesButton, productosButton)); // junta los tres botones

        cargarPrincipal(); // arranca mostrando la pantalla de bienvenida
    }

    /**
     * Cambia la vista del panel derecho a aquella de un archivo FXML a cargar
     * @param fxml Vista a cargar
     * @param boton Boton que realiza la accion, usado para agregar feedback visual
     */
    private void cargarVista(String fxml, Button boton)
    {
        try
        {
            // Si el nombre no trae la extension ".fxml" se le agrega automaticamente
            if (!fxml.endsWith(".fxml")) {
                fxml +=  ".fxml";
            }

            // Busca el archivo de la vista en la ruta
            URL vista = getClass().getResource(RUTA_VISTAS + fxml); // junta ruta y nombre

            // Si no encuentra la vista detiene el proceso y avisa con un error
            if (vista == null) {
                throw new IOException("Vista no encontrada: " + RUTA_VISTAS + fxml);
            }

            // Carga la pantalla nueva
            Parent vistaCargada = FXMLLoader.load(vista); // lee el FXML
            vboxVista.getChildren().setAll(vistaCargada); // reemplaza lo que habia en el panel

            // Recorre los botones del menu, dejando en negrita el seleccionado y los demas normales
            for (Button b : botonesMenu) { // pasa por cada boton
                Boolean bold = (boton != null && b == boton); // el seleccionado queda en negrita
                b.setFont(Font.font(b.getFont().getFamily(), (bold ? FontWeight.BOLD : FontWeight.NORMAL), b.getFont().getSize())); // y lo aplica
            }
        }
        catch (IOException e) { // si no se pudo leer la vista
            // Lanza un error y regresa al menu principal
            // si falla la lectura del FXML o la conexion a la BDD.
            cargarPrincipal();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar vista",
                    "Se ha producido un error al cargar la vista (:" + fxml + ")\n" + e.getMessage()); // lo muestra en pantalla
        }
    }

    /**
     * Boton que carga la pantalla de clientes
     */
    @FXML
    void onClientes(ActionEvent event) { // al apretar el boton de clientes
        cargarVista("cliente/clienteView", clientesButton); // cambia a esa vista
    }

    /**
     * Boton que carga la pantalla de pedidos
     */
    @FXML
    void onPedidos(ActionEvent event) { // al apretar el boton de pedidos
        cargarVista("pedido/pedidoView", pedidosButton); // cambia a esa vista
    }

    /**
     * Boton que carga la pantalla de productos
     */
    @FXML
    void onProductos(ActionEvent event) { // al apretar el boton de productos
        cargarVista("producto/productoView", productosButton); // cambia a esa vista
    }

    /**
     * Carga el menu principal. (Bienvenida)
     */
    void cargarPrincipal() { // muestra la pantalla de inicio
        cargarVista("inicio/inicioView", null); // sin boton seleccionado
    }
}
