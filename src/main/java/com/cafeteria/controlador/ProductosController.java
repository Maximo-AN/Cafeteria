package com.cafeteria.controlador;

import com.cafeteria.app.App;
import com.cafeteria.dao.ProductoDAO;
import com.cafeteria.modelo.Producto;
import com.cafeteria.seguridad.Permiso;
import com.cafeteria.seguridad.SesionActual;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

public class ProductosController implements Initializable {

    @FXML private VBox cardFormulario;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cboCategoria;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtPrecio;
    @FXML private Button btnGuardar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;

    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, Integer> colId;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colCategoria;
    @FXML private TableColumn<Producto, String> colDescripcion;
    @FXML private TableColumn<Producto, Double> colPrecio;

    private final ProductoDAO dao = new ProductoDAO();
    private Producto seleccionado = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cboCategoria.setItems(FXCollections.observableArrayList("Café Caliente", "Bebidas Frías", "Repostería", "Alimentos"));
        cboCategoria.getSelectionModel().selectFirst();

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        tablaProductos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Permiso fijo: Si es EMPLEADO, solo lectura del menú
        boolean puedeEditar = SesionActual.getInstancia().tienePermiso(Permiso.GESTIONAR_PRODUCTOS);
        cardFormulario.setVisible(puedeEditar);
        cardFormulario.setManaged(puedeEditar);

        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                seleccionado = n;
                txtNombre.setText(n.getNombre());
                cboCategoria.setValue(n.getCategoria());
                txtDescripcion.setText(n.getDescripcion());
                txtPrecio.setText(String.valueOf(n.getPrecio()));
            }
        });

        cargarTabla();
    }

    private void cargarTabla() {
        tablaProductos.setItems(FXCollections.observableArrayList(dao.listarTodos()));
    }

    @FXML
    public void guardarProducto(ActionEvent e) {
        Producto p = leerFormulario();
        if (p == null) return;
        if (dao.guardar(p)) {
            cargarTabla();
            limpiar(null);
            alerta(Alert.AlertType.INFORMATION, "Guardado", "Producto agregado al menú.");
        }
    }

    @FXML
    public void actualizarProducto(ActionEvent e) {
        if (seleccionado == null) {
            alerta(Alert.AlertType.WARNING, "Aviso", "Selecciona un producto de la tabla.");
            return;
        }
        Producto p = leerFormulario();
        if (p == null) return;
        p.setId(seleccionado.getId());
        if (dao.actualizar(p)) {
            cargarTabla();
            limpiar(null);
            alerta(Alert.AlertType.INFORMATION, "Actualizado", "Producto actualizado correctamente.");
        }
    }

    @FXML
    public void eliminarProducto(ActionEvent e) {
        if (seleccionado == null) {
            alerta(Alert.AlertType.WARNING, "Aviso", "Selecciona el producto a eliminar.");
            return;
        }
        if (dao.eliminar(seleccionado.getId())) {
            cargarTabla();
            limpiar(null);
            alerta(Alert.AlertType.INFORMATION, "Eliminado", "Producto eliminado del catálogo.");
        } else {
            alerta(Alert.AlertType.ERROR, "No se puede eliminar", "Este producto ya tiene ventas asociadas.");
        }
    }

    @FXML
    public void limpiar(ActionEvent e) {
        seleccionado = null;
        tablaProductos.getSelectionModel().clearSelection();
        txtNombre.clear();
        txtDescripcion.clear();
        txtPrecio.clear();
        cboCategoria.getSelectionModel().selectFirst();
    }

    private Producto leerFormulario() {
        if (txtNombre.getText().trim().isEmpty() || txtPrecio.getText().trim().isEmpty() || cboCategoria.getValue() == null) {
            alerta(Alert.AlertType.WARNING, "Campos vacíos", "Completa nombre, categoría y precio.");
            return null;
        }
        try {
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            if (precio <= 0) {
                alerta(Alert.AlertType.WARNING, "Precio inválido", "El precio debe ser mayor a 0.");
                return null;
            }
            return new Producto(0, txtNombre.getText().trim(), cboCategoria.getValue(), txtDescripcion.getText().trim(), precio);
        } catch (NumberFormatException ex) {
            alerta(Alert.AlertType.ERROR, "Error", "El precio debe ser un número válido.");
            return null;
        }
    }

    @FXML public void volverAVentas(ActionEvent e) {
        try { App.setRoot("ventas"); } catch (IOException ex) { System.err.println(ex.getMessage()); }
    }

    private void alerta(Alert.AlertType tipo, String t, String m) {
        Alert a = new Alert(tipo);
        a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait();
    }
}