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

public class DashboardController {
    /**
     * La ruta de las vistas
     */
    private static final String RUTA_VISTAS = "/cl/duoc/gamesfactoryfx/view/";

    /**
     * Botones del menu lateral
     */
    @FXML private Button clientesButton;
    @FXML private Button pedidosButton;
    @FXML private Button productosButton;

    /**
     * Contenedor donde se muestran las distintas pantallas
     */
    @FXML private VBox vboxVista;

    /**
     * Lista para guardar los botones del menu
     */
    private ArrayList<Button> botonesMenu = new ArrayList<>();

    /**
     * Guarda los botones de la lista
     */
    @FXML
    public void initialize() {
        botonesMenu.addAll(List.of(pedidosButton, clientesButton, productosButton));

        cargarPrincipal();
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
            URL vista = getClass().getResource(RUTA_VISTAS + fxml);

            // Si no encuentra la vista detiene el proceso y avisa con un error
            if (vista == null) {
                throw new IOException("Vista no encontrada: " + RUTA_VISTAS + fxml);
            }

            // Carga la pantalla nueva
            Parent vistaCargada = FXMLLoader.load(vista);
            vboxVista.getChildren().setAll(vistaCargada);

            // Recorre los botones del menu, dejando en negrita el seleccionado y los demas normales
            for (Button b : botonesMenu)
            {
                Boolean bold = (boton != null && b == boton);
                b.setFont(Font.font(b.getFont().getFamily(), (bold ? FontWeight.BOLD : FontWeight.NORMAL), b.getFont().getSize()));
            }
        }
        catch (IOException e)
        {
            // Lanza un error y regresa al menu principal
            // si falla la lectura del FXML o la conexion a la BDD.
            cargarPrincipal();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar vista",
                    "Se ha producido un error al cargar la vista (:" + fxml + ")\n" + e.getMessage());
        }
    }

    /**
     * Boton que carga la pantalla de clientes
     */
    @FXML
    void onClientes(ActionEvent event) {
        cargarVista("cliente/clienteView", clientesButton);
    }

    /**
     * Boton que carga la pantalla de pedidos
     */
    @FXML
    void onPedidos(ActionEvent event) {
        cargarVista("pedido/pedidoView", pedidosButton);
    }

    /**
     * Boton que carga la pantalla de productos
     */
    @FXML
    void onProductos(ActionEvent event) {
        cargarVista("producto/productoView", productosButton);
    }

    /**
     * Carga el menu principal. (Bienvenida)
     */
    void cargarPrincipal() {
        cargarVista("inicio/inicioView", null);
    }
}