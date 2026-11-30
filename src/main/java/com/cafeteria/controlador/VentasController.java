package com.cafeteria.controlador;

import com.cafeteria.app.App;
import com.cafeteria.dao.ProductoDAO;
import com.cafeteria.dao.VentaDAO;
import com.cafeteria.modelo.Producto;
import com.cafeteria.modelo.Venta;
import com.cafeteria.seguridad.Permiso;
import com.cafeteria.seguridad.SesionActual;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.FlowPane;

public class VentasController implements Initializable {

    @FXML private Label lblUsuarioActivo;
    @FXML private Label lblRolActivo;
    @FXML private Button btnNavProductos;
    @FXML private Button btnNavPersonal;
    @FXML private Button btnNavHistorial;

    @FXML private FlowPane flowProductos;
    @FXML private TextField txtBuscarMenu;
    @FXML private TextField txtPropina;
    @FXML private Label lblSubtotal;
    @FXML private Label lblPropina;
    @FXML private Label lblTotal;

    @FXML private TableView<Venta> tablaComanda;
    @FXML private TableColumn<Venta, String> colProd;
    @FXML private TableColumn<Venta, Integer> colCant;
    @FXML private TableColumn<Venta, Double> colPrecio;
    @FXML private TableColumn<Venta, Double> colSub;

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final VentaDAO ventaDAO = new VentaDAO();
    private List<Producto> catalogoCompleto;
    private String categoriaActual = "Todas";
    private final ObservableList<Venta> comanda = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        aplicarPermisosBarra();

        colProd.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colCant.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        colSub.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        tablaComanda.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tablaComanda.setItems(comanda);

        catalogoCompleto = productoDAO.listarTodos();
        renderizarTarjetas();

        txtBuscarMenu.textProperty().addListener((obs, o, n) -> renderizarTarjetas());
        txtPropina.textProperty().addListener((obs, o, n) -> recalcularResumen());
        recalcularResumen();
    }

    private void aplicarPermisosBarra() {
        SesionActual sesion = SesionActual.getInstancia();
        lblUsuarioActivo.setText(sesion.getEmpleadoLogueado().getNombre());
        lblRolActivo.setText(sesion.getUsuarioLogueado().getRol().name());

        boolean verProd = sesion.tienePermiso(Permiso.VER_PRODUCTOS);
        btnNavProductos.setVisible(verProd);
        btnNavProductos.setManaged(verProd);

        boolean verPersonal = sesion.tienePermiso(Permiso.GESTIONAR_EMPLEADOS)
                || sesion.tienePermiso(Permiso.GESTIONAR_USUARIOS);
        btnNavPersonal.setVisible(verPersonal);
        btnNavPersonal.setManaged(verPersonal);

        boolean verHist = sesion.tienePermiso(Permiso.VER_HISTORIAL_VENTAS);
        btnNavHistorial.setVisible(verHist);
        btnNavHistorial.setManaged(verHist);
    }

    private void renderizarTarjetas() {
        flowProductos.getChildren().clear();
        String filtro = txtBuscarMenu.getText() == null ? "" : txtBuscarMenu.getText().trim().toLowerCase();

        List<Producto> filtrados = catalogoCompleto.stream()
                .filter(p -> "Todas".equals(categoriaActual) || p.getCategoria().equalsIgnoreCase(categoriaActual))
                .filter(p -> filtro.isEmpty() || p.getNombre().toLowerCase().contains(filtro))
                .collect(Collectors.toList());

        for (Producto p : filtrados) {
            Button tile = new Button(p.getNombre() + "\n$" + String.format("%.2f", p.getPrecio()));
            tile.getStyleClass().add("product-tile");
            tile.setOnAction(e -> agregarProductoAComanda(p));
            flowProductos.getChildren().add(tile);
        }
    }

    private void agregarProductoAComanda(Producto p) {
        for (Venta item : comanda) {
            if (item.getIdProd() == p.getId()) {
                item.setCantidad(item.getCantidad() + 1);
                item.setSubtotal(p.venta(item.getCantidad()));
                tablaComanda.refresh();
                recalcularResumen();
                return;
            }
        }
        Venta nuevaLinea = new Venta();
        nuevaLinea.setIdProd(p.getId());
        nuevaLinea.setIdEmp(SesionActual.getInstancia().getEmpleadoLogueado().getRfc());
        nuevaLinea.setNombreProducto(p.getNombre());
        nuevaLinea.setPrecioUnitario(p.getPrecio());
        nuevaLinea.setCantidad(1);
        nuevaLinea.setSubtotal(p.venta(1));
        comanda.add(nuevaLinea);
        recalcularResumen();
    }

    @FXML public void filtrarTodas(ActionEvent e) { categoriaActual = "Todas"; renderizarTarjetas(); }
    @FXML public void filtrarCaliente(ActionEvent e) { categoriaActual = "Café Caliente"; renderizarTarjetas(); }
    @FXML public void filtrarFrias(ActionEvent e) { categoriaActual = "Bebidas Frías"; renderizarTarjetas(); }
    @FXML public void filtrarReposteria(ActionEvent e) { categoriaActual = "Repostería"; renderizarTarjetas(); }

    @FXML
    public void sumarCantidad(ActionEvent e) {
        Venta sel = tablaComanda.getSelectionModel().getSelectedItem();
        if (sel != null) {
            sel.setCantidad(sel.getCantidad() + 1);
            sel.recalcularTotales();
            tablaComanda.refresh();
            recalcularResumen();
        }
    }

    @FXML
    public void restarCantidad(ActionEvent e) {
        Venta sel = tablaComanda.getSelectionModel().getSelectedItem();
        if (sel != null) {
            if (sel.getCantidad() > 1) {
                sel.setCantidad(sel.getCantidad() - 1);
                sel.recalcularTotales();
                tablaComanda.refresh();
            } else {
                comanda.remove(sel);
            }
            recalcularResumen();
        }
    }

    @FXML
    public void quitarSeleccionado(ActionEvent e) {
        Venta sel = tablaComanda.getSelectionModel().getSelectedItem();
        if (sel != null) {
            comanda.remove(sel);
            recalcularResumen();
        }
    }

    @FXML
    public void propinaDiez(ActionEvent e) {
        double sub = calcularSubtotalComanda();
        txtPropina.setText(String.format("%.2f", sub * 0.10).replace(",", "."));
    }

    @FXML
    public void propinaQuince(ActionEvent e) {
        double sub = calcularSubtotalComanda();
        txtPropina.setText(String.format("%.2f", sub * 0.15).replace(",", "."));
    }

    @FXML
    public void limpiarComanda(ActionEvent e) {
        comanda.clear();
        txtPropina.setText("0");
        recalcularResumen();
    }

    private double calcularSubtotalComanda() {
        return comanda.stream().mapToDouble(Venta::getSubtotal).sum();
    }

    private double leerPropina() {
        try {
            double p = Double.parseDouble(txtPropina.getText().trim());
            return Math.max(0.0, p);
        } catch (Exception e) {
            return 0.0;
        }
    }

    private void recalcularResumen() {
        double sub = calcularSubtotalComanda();
        double prop = leerPropina();
        double tot = sub + prop;
        lblSubtotal.setText(String.format("$%.2f", sub));
        lblPropina.setText(String.format("$%.2f", prop));
        lblTotal.setText(String.format("$%.2f", tot));
    }

    @FXML
    public void cobrarVenta(ActionEvent e) {
        if (comanda.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Comanda vacía", "Selecciona al menos un producto del menú.");
            return;
        }

        String resumenProductos = comanda.stream()
                .map(v -> v.getCantidad() + "x " + v.getNombreProducto())
                .collect(Collectors.joining(", "));
        int cantidadTotal = comanda.stream().mapToInt(Venta::getCantidad).sum();
        double subtotalTotal = Math.round(calcularSubtotalComanda() * 100.0) / 100.0;
        double propinaTotal = Math.round(leerPropina() * 100.0) / 100.0;
        double granTotal = Math.round((subtotalTotal + propinaTotal) * 100.0) / 100.0;

        Venta ventaUnica = new Venta();
        ventaUnica.setNombreProducto(resumenProductos);
        ventaUnica.setIdEmp(SesionActual.getInstancia().getEmpleadoLogueado().getRfc());
        ventaUnica.setCantidad(cantidadTotal);
        ventaUnica.setSubtotal(subtotalTotal);
        ventaUnica.setPropina(propinaTotal);
        ventaUnica.setTotal(granTotal);

        if (ventaDAO.guardar(ventaUnica)) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Venta Registrada",
                    "Cobro completado con éxito.\nTotal cobrado: $" + String.format("%.2f", granTotal));
            limpiarComanda(null);
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo guardar la venta en la base de datos.");
        }
    }

    @FXML public void irAProductos(ActionEvent e) { navegar("productos"); }
    @FXML public void irAPersonal(ActionEvent e) { navegar("personal"); }
    @FXML public void irAHistorial(ActionEvent e) { navegar("historial_ventas"); }
    @FXML public void cerrarSesion(ActionEvent e) {
        SesionActual.getInstancia().cerrarSesion();
        navegar("login");
    }

    private void navegar(String vista) {
        try { App.setRoot(vista); } catch (IOException ex) { System.err.println(ex.getMessage()); }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}