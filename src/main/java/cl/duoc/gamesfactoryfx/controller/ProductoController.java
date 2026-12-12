package cl.duoc.gamesfactoryfx.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;
import java.util.List;

public class ProductoController {

    @FXML
    private Button agregarProductoButton;

    @FXML
    private TableColumn<?, ?> colEspecial;

    @FXML
    private TableColumn<?, ?> colId;

    @FXML
    private TableColumn<?, ?> colNombre;

    @FXML
    private TableColumn<?, ?> colPlataforma;

    @FXML
    private TableColumn<?, ?> colPrecio;

    @FXML
    private TableColumn<?, ?> colSku;

    @FXML
    private TableColumn<?, ?> colStock;

    @FXML
    private TableColumn<?, ?> colTipo;

    @FXML
    private TableColumn<?, ?> colUsado;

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
    private TableView<?> tablaProductos;

    @FXML
    private ComboBox<?> tipoBox;

    @FXML
    private CheckBox usadoCheck;


    @FXML
    void onAgregarProducto(ActionEvent event) {
    }

    @FXML
    void onEliminarProducto(ActionEvent event) {

    }

    @FXML
    void onModificarProducto(ActionEvent event) {

    }

    @FXML
    void onAgregarNuevoProducto(ActionEvent event) {
        System.out.println("ABRIR VENTANA AQUI");
    }

}