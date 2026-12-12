package cl.duoc.gamesfactoryfx.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class PedidoController {

    @FXML
    private Button agregarPedidoButton;

    @FXML
    private TableColumn<?, ?> colCliente;

    @FXML
    private TableColumn<?, ?> colEstado;

    @FXML
    private TableColumn<?, ?> colFechas;

    @FXML
    private TableColumn<?, ?> colId;

    @FXML
    private TableColumn<?, ?> colProductos;

    @FXML
    private TableColumn<?, ?> colValor;

    @FXML
    private Button eliminarPedidoButton;

    @FXML
    private TextField idClienteField;

    @FXML
    private TextField idField;

    @FXML
    private Button modificarPedidoButton;

    @FXML
    private TextField productosField;

    @FXML
    private TableView<?> tablaPedidos;

    @FXML
    void onAgregarPedido(ActionEvent event) {


    }

    @FXML
    void onEliminarPedido(ActionEvent event) {

    }

    @FXML
    void onModificarPedido(ActionEvent event) {

    }

    @FXML
    void onAgregarNuevoPedido(ActionEvent event) {
        System.out.println("ABRIR VENTANA AQUI");
    }

}
