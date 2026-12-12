package cl.duoc.gamesfactoryfx.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class DashboardController
{
    private static final String RUTA_VISTAS = "/cl/duoc/gamesfactoryfx/view/";

    @FXML
    private Button clientesButton;

    @FXML
    private Button pedidosButton;

    @FXML
    private Button productosButton;

    @FXML
    private VBox vboxVista;

    private ArrayList<Button> botonesMenu = new ArrayList<>();

    @FXML
    public void initialize()
    {
        botonesMenu.addAll(List.of(pedidosButton, clientesButton, productosButton));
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
            if (!fxml.endsWith(".fxml"))
            {
                fxml +=  ".fxml";
            }

            URL vista = getClass().getResource(RUTA_VISTAS + fxml);

            if (vista == null)
            {
                throw new IllegalArgumentException("Vista no encontrada: " + RUTA_VISTAS + fxml);
            }

            Parent vistaCargada = FXMLLoader.load(vista);
            vboxVista.getChildren().setAll(vistaCargada);

            for (Button b : botonesMenu)
            {
                Boolean bold = (b == boton);

                b.setFont(Font.font(b.getFont().getFamily(), (bold ? FontWeight.BOLD : FontWeight.NORMAL), b.getFont().getSize()));
            }
        }
        catch (IOException e)
        {
            throw new RuntimeException("Error cargando la vista " + fxml, e);
        }
    }

    @FXML
    void onClientes(ActionEvent event) {
        cargarVista("cliente/clienteView", clientesButton);
    }

    @FXML
    void onPedidos(ActionEvent event) {
        cargarVista("pedido/pedidoView", pedidosButton);
    }

    @FXML
    void onProductos(ActionEvent event) {
        cargarVista("producto/productoView", productosButton);
    }

}