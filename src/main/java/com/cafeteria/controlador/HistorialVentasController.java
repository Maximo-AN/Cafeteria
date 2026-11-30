package com.cafeteria.controlador;

import com.cafeteria.app.App;
import com.cafeteria.dao.EmpleadoDAO;
import com.cafeteria.dao.VentaDAO;
import com.cafeteria.modelo.Empleado;
import com.cafeteria.modelo.Venta;
import com.cafeteria.seguridad.Rol;
import com.cafeteria.seguridad.SesionActual;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;

public class HistorialVentasController implements Initializable {

    @FXML private Label lblTotalIngresos;
    @FXML private Label lblTotalPropinas;
    @FXML private Label lblTotalRegistros;
    @FXML private Button btnEliminarVenta;

    // Filtros
    @FXML private ComboBox<String> cboFiltroEmpleado;
    @FXML private ComboBox<String> cboFiltroPeriodo;
    @FXML private DatePicker dpDesde;
    @FXML private DatePicker dpHasta;
    @FXML private TextField txtBuscarVenta;
    @FXML private CheckBox chkSoloConPropina;

    // Tabla
    @FXML private TableView<Venta> tablaHistorial;
    @FXML private TableColumn<Venta, Integer> colId;
    @FXML private TableColumn<Venta, String> colProd;
    @FXML private TableColumn<Venta, String> colEmp;
    @FXML private TableColumn<Venta, Integer> colCant;
    @FXML private TableColumn<Venta, Double> colSub;
    @FXML private TableColumn<Venta, Double> colProp;
    @FXML private TableColumn<Venta, Double> colTot;
    @FXML private TableColumn<Venta, String> colFecha;

    private final VentaDAO ventaDAO = new VentaDAO();
    private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();
    private List<Venta> todasLasVentas = new ArrayList<>();
    private boolean actualizandoFechas = false;

    private static final String TODOS_EMPLEADOS = "Todos los empleados";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Solo Administrador o Gerente pueden cancelar ventas
        boolean puedeEliminar = SesionActual.getInstancia().getUsuarioLogueado().getRol() != Rol.EMPLEADO;
        btnEliminarVenta.setVisible(puedeEliminar);
        btnEliminarVenta.setManaged(puedeEliminar);

        configurarColumnas();
        configurarFiltros();
        recargarDatos();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProd.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colEmp.setCellValueFactory(new PropertyValueFactory<>("idEmp"));
        colCant.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colSub.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        colProp.setCellValueFactory(new PropertyValueFactory<>("propina"));
        colTot.setCellValueFactory(new PropertyValueFactory<>("total"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaHora"));

        // Formato $0.00 en columnas de dinero
        formatearMoneda(colSub);
        formatearMoneda(colProp);
        formatearMoneda(colTot);

        // Tooltip para leer productos completos al pasar el mouse
        colProd.setCellFactory(col -> new TableCell<Venta, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setTooltip(null);
                } else {
                    setText(item);
                    setTooltip(new Tooltip(item.replace(", ", "\n")));
                }
            }
        });

        // Doble clic en una fila para ver detalle completo del ticket
        tablaHistorial.setRowFactory(tv -> {
            TableRow<Venta> fila = new TableRow<>();
            fila.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !fila.isEmpty()) {
                    mostrarDetalleTicket(fila.getItem());
                }
            });
            return fila;
        });

        tablaHistorial.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void formatearMoneda(TableColumn<Venta, Double> columna) {
        columna.setCellFactory(col -> new TableCell<Venta, Double>() {
            @Override
            protected void updateItem(Double valor, boolean empty) {
                super.updateItem(valor, empty);
                setText(empty || valor == null ? null : String.format("$%.2f", valor));
            }
        });
    }

    private void configurarFiltros() {
        // Poblar empleados: "RFC - Nombre"
        List<String> opcionesEmp = new ArrayList<>();
        opcionesEmp.add(TODOS_EMPLEADOS);
        for (Empleado emp : empleadoDAO.listarTodos()) {
            opcionesEmp.add(emp.getRfc() + " - " + emp.getNombre());
        }
        cboFiltroEmpleado.setItems(FXCollections.observableArrayList(opcionesEmp));
        cboFiltroEmpleado.setValue(TODOS_EMPLEADOS);

        // Periodos rápidos
        cboFiltroPeriodo.setItems(FXCollections.observableArrayList(
                "Todas las fechas",
                "Hoy",
                "Ayer",
                "Últimos 7 días",
                "Este mes",
                "Personalizado"
        ));
        cboFiltroPeriodo.setValue("Todas las fechas");

        cboFiltroPeriodo.valueProperty().addListener((obs, o, n) -> {
            if (n == null || actualizandoFechas) return;
            actualizandoFechas = true;
            LocalDate hoy = LocalDate.now();
            switch (n) {
                case "Todas las fechas":
                    dpDesde.setValue(null);
                    dpHasta.setValue(null);
                    break;
                case "Hoy":
                    dpDesde.setValue(hoy);
                    dpHasta.setValue(hoy);
                    break;
                case "Ayer":
                    dpDesde.setValue(hoy.minusDays(1));
                    dpHasta.setValue(hoy.minusDays(1));
                    break;
                case "Últimos 7 días":
                    dpDesde.setValue(hoy.minusDays(6));
                    dpHasta.setValue(hoy);
                    break;
                case "Este mes":
                    dpDesde.setValue(hoy.withDayOfMonth(1));
                    dpHasta.setValue(hoy);
                    break;
                default:
                    break;
            }
            actualizandoFechas = false;
            aplicarFiltros();
        });

        dpDesde.valueProperty().addListener((obs, o, n) -> {
            if (!actualizandoFechas) {
                actualizandoFechas = true;
                cboFiltroPeriodo.setValue("Personalizado");
                actualizandoFechas = false;
                aplicarFiltros();
            }
        });

        dpHasta.valueProperty().addListener((obs, o, n) -> {
            if (!actualizandoFechas) {
                actualizandoFechas = true;
                cboFiltroPeriodo.setValue("Personalizado");
                actualizandoFechas = false;
                aplicarFiltros();
            }
        });

        cboFiltroEmpleado.valueProperty().addListener((obs, o, n) -> aplicarFiltros());
        txtBuscarVenta.textProperty().addListener((obs, o, n) -> aplicarFiltros());
        chkSoloConPropina.selectedProperty().addListener((obs, o, n) -> aplicarFiltros());
    }

    private void recargarDatos() {
        todasLasVentas = ventaDAO.listarTodos();
        aplicarFiltros();
    }

    private void aplicarFiltros() {
        String empSeleccionado = cboFiltroEmpleado.getValue();
        String rfcFiltro = (empSeleccionado != null && !TODOS_EMPLEADOS.equals(empSeleccionado))
                ? empSeleccionado.split(" - ")[0]
                : null;

        LocalDate desde = dpDesde.getValue();
        LocalDate hasta = dpHasta.getValue();
        String busqueda = txtBuscarVenta.getText() == null ? "" : txtBuscarVenta.getText().trim().toLowerCase();
        boolean soloPropina = chkSoloConPropina.isSelected();

        List<Venta> filtradas = todasLasVentas.stream()
                .filter(v -> rfcFiltro == null || rfcFiltro.equalsIgnoreCase(v.getIdEmp()))
                .filter(v -> !soloPropina || v.getPropina() > 0)
                .filter(v -> coincideFecha(v.getFechaHora(), desde, hasta))
                .filter(v -> busqueda.isEmpty()
                        || v.getNombreProducto().toLowerCase().contains(busqueda)
                        || v.getIdEmp().toLowerCase().contains(busqueda)
                        || String.valueOf(v.getId()).equals(busqueda.replace("#", "")))
                .collect(Collectors.toList());

        tablaHistorial.setItems(FXCollections.observableArrayList(filtradas));

        // Recalcular tarjetas KPI según el filtro activo
        double ingresos = filtradas.stream().mapToDouble(Venta::getTotal).sum();
        double propinas = filtradas.stream().mapToDouble(Venta::getPropina).sum();
        lblTotalIngresos.setText(String.format("$%.2f", ingresos));
        lblTotalPropinas.setText(String.format("$%.2f", propinas));
        lblTotalRegistros.setText(String.valueOf(filtradas.size()));
    }

    private boolean coincideFecha(String fechaHora, LocalDate desde, LocalDate hasta) {
        if (desde == null && hasta == null) return true;
        if (fechaHora == null || fechaHora.length() < 10) return false;
        try {
            LocalDate fechaVenta = LocalDate.parse(fechaHora.substring(0, 10));
            if (desde != null && fechaVenta.isBefore(desde)) return false;
            if (hasta != null && fechaVenta.isAfter(hasta)) return false;
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void mostrarDetalleTicket(Venta v) {
        String detalle = "Ticket #" + v.getId() + "\n"
                + "Fecha: " + v.getFechaHora() + "\n"
                + "Atendió (RFC): " + v.getIdEmp() + "\n\n"
                + "Productos (" + v.getCantidad() + " artículos):\n• "
                + v.getNombreProducto().replace(", ", "\n• ") + "\n\n"
                + String.format("Subtotal: $%.2f\nPropina: $%.2f\nTOTAL: $%.2f",
                        v.getSubtotal(), v.getPropina(), v.getTotal());
        alerta(Alert.AlertType.INFORMATION, "Detalle de Venta #" + v.getId(), detalle);
    }

    @FXML
    public void limpiarFiltros(ActionEvent e) {
        actualizandoFechas = true;
        cboFiltroEmpleado.setValue(TODOS_EMPLEADOS);
        cboFiltroPeriodo.setValue("Todas las fechas");
        dpDesde.setValue(null);
        dpHasta.setValue(null);
        txtBuscarVenta.clear();
        chkSoloConPropina.setSelected(false);
        actualizandoFechas = false;
        aplicarFiltros();
    }

    @FXML
    public void eliminarVentaSeleccionada(ActionEvent e) {
        Venta sel = tablaHistorial.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerta(Alert.AlertType.WARNING, "Aviso", "Selecciona una venta de la tabla.");
            return;
        }
        if (ventaDAO.eliminar(sel.getId())) {
            recargarDatos();
            alerta(Alert.AlertType.INFORMATION, "Eliminada", "Venta #" + sel.getId() + " eliminada.");
        } else {
            alerta(Alert.AlertType.ERROR, "Error", "No se pudo eliminar la venta.");
        }
    }

    @FXML
    public void volverAVentas(ActionEvent e) {
        try {
            App.setRoot("ventas");
        } catch (IOException ex) {
            System.err.println(ex.getMessage());
        }
    }

    private void alerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}