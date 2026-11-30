package com.cafeteria.controlador;

import com.cafeteria.app.App;
import com.cafeteria.dao.EmpleadoDAO;
import com.cafeteria.dao.UsuarioDAO;
import com.cafeteria.modelo.Empleado;
import com.cafeteria.modelo.Usuario;
import com.cafeteria.seguridad.Rol;
import com.cafeteria.seguridad.SesionActual;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class PersonalController implements Initializable {

    @FXML private TabPane tabPanePersonal;
    @FXML private Tab tabUsuarios;

    // Empleados
    @FXML private TextField txtRfc;
    @FXML private TextField txtNombreEmp;
    @FXML private ComboBox<Usuario> cboUsuarioAsignado;
    @FXML private TableView<Empleado> tablaEmpleados;
    @FXML private TableColumn<Empleado, String> colRfc;
    @FXML private TableColumn<Empleado, String> colNombreEmp;
    @FXML private TableColumn<Empleado, Integer> colIdUserEmp;

    // Usuarios
    @FXML private TextField txtUser;
    @FXML private PasswordField txtPass;
    @FXML private ComboBox<Rol> cboRol;
    @FXML private TableView<Usuario> tablaUsuarios;
    @FXML private TableColumn<Usuario, Integer> colIdUser;
    @FXML private TableColumn<Usuario, String> colUsername;
    @FXML private TableColumn<Usuario, Rol> colRolUser;

    private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private List<Usuario> todosUsuarios = new ArrayList<>();
    private List<Empleado> todosEmpleados = new ArrayList<>();
    private Empleado empSel = null;
    private Usuario userSel = null;

    private boolean esAdministrador() {
        return SesionActual.getInstancia().getUsuarioLogueado().getRol() == Rol.ADMINISTRADOR;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        Rol rolSesion = SesionActual.getInstancia().getUsuarioLogueado().getRol();
        // Solo oculta la pestaña Usuarios si entrara un EMPLEADO
        if (rolSesion == Rol.EMPLEADO) {
            tabPanePersonal.getTabs().remove(tabUsuarios);
        }

        colRfc.setCellValueFactory(new PropertyValueFactory<>("rfc"));
        colNombreEmp.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colIdUserEmp.setCellValueFactory(new PropertyValueFactory<>("idUser"));
        tablaEmpleados.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colIdUser.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("user"));
        colRolUser.setCellValueFactory(new PropertyValueFactory<>("rol"));
        tablaUsuarios.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        if (esAdministrador()) {
            // Si prefieres permitir solo 1 administrador en todo el sistema, cambia Rol.values() por:
            // Rol.GERENTE, Rol.EMPLEADO
            cboRol.setItems(FXCollections.observableArrayList(Rol.values()));
        } else {
            // El gerente únicamente puede registrar usuarios con rol EMPLEADO
            cboRol.setItems(FXCollections.observableArrayList(Rol.EMPLEADO));
        }
        cboRol.getSelectionModel().select(Rol.EMPLEADO);

        tablaEmpleados.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                empSel = n;
                txtRfc.setText(n.getRfc());
                txtRfc.setDisable(true);
                txtNombreEmp.setText(n.getNombre());
                actualizarComboUsuarios(n.getIdUser());
                cboUsuarioAsignado.setValue(null);
                if (n.getIdUser() != null) {
                    for (Usuario u : cboUsuarioAsignado.getItems()) {
                        if (u.getId() == n.getIdUser()) {
                            cboUsuarioAsignado.setValue(u);
                            break;
                        }
                    }
                }
            }
        });

        tablaUsuarios.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                userSel = n;
                txtUser.setText(n.getUser());
                txtPass.setText(n.getPass());
                cboRol.setValue(n.getRol());
            }
        });

        recargarTodo();
    }

    private void recargarTodo() {
        todosUsuarios = usuarioDAO.listarTodos();
        todosEmpleados = empleadoDAO.listarTodos();

        if (esAdministrador()) {
            tablaUsuarios.setItems(FXCollections.observableArrayList(todosUsuarios));
        } else {
            List<Usuario> soloEmpleados = todosUsuarios.stream()
                    .filter(u -> u.getRol() == Rol.EMPLEADO)
                    .collect(Collectors.toList());
            tablaUsuarios.setItems(FXCollections.observableArrayList(soloEmpleados));
        }

        tablaEmpleados.setItems(FXCollections.observableArrayList(todosEmpleados));
        actualizarComboUsuarios(empSel != null ? empSel.getIdUser() : null);
    }

    /**
     * Llena el ComboBox solo con usuarios que NO estén asignados a otro empleado
     * (y únicamente con rol EMPLEADO si quien opera es Gerente).
     */
    private void actualizarComboUsuarios(Integer idUsuarioActual) {
        Set<Integer> idsOcupados = todosEmpleados.stream()
                .map(Empleado::getIdUser)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        List<Usuario> disponibles = todosUsuarios.stream()
                .filter(u -> !idsOcupados.contains(u.getId())
                        || (idUsuarioActual != null && u.getId() == idUsuarioActual))
                .filter(u -> esAdministrador() || u.getRol() == Rol.EMPLEADO)
                .collect(Collectors.toList());

        cboUsuarioAsignado.setItems(FXCollections.observableArrayList(disponibles));
    }

    private boolean puedeGestionarEmpleado(Empleado emp) {
        if (esAdministrador() || emp.getIdUser() == null) {
            return true;
        }
        return todosUsuarios.stream()
                .filter(u -> u.getId() == emp.getIdUser())
                .findFirst()
                .map(u -> u.getRol() == Rol.EMPLEADO)
                .orElse(true);
    }

    // --- CRUD EMPLEADOS ---
    @FXML
    public void guardarEmpleado(ActionEvent e) {
        String rfc = txtRfc.getText().trim().toUpperCase();
        String nombre = txtNombreEmp.getText().trim();
        if (rfc.isEmpty() || nombre.isEmpty()) {
            alerta(Alert.AlertType.WARNING, "Aviso", "Ingresa RFC y Nombre.");
            return;
        }

        Usuario uSel = cboUsuarioAsignado.getValue();
        if (uSel != null && !esAdministrador() && uSel.getRol() != Rol.EMPLEADO) {
            alerta(Alert.AlertType.WARNING, "Permiso denegado", "Solo un administrador puede asignar cuentas de gerente o administrador.");
            return;
        }

        Integer idU = uSel != null ? uSel.getId() : null;
        if (empleadoDAO.guardar(new Empleado(rfc, nombre, idU))) {
            limpiarEmpleado(null);
            recargarTodo();
            alerta(Alert.AlertType.INFORMATION, "Éxito", "Empleado registrado.");
        } else {
            alerta(Alert.AlertType.ERROR, "Error", "RFC duplicado o usuario ya asignado a otro empleado.");
        }
    }

    @FXML
    public void actualizarEmpleado(ActionEvent e) {
        if (empSel == null) {
            alerta(Alert.AlertType.WARNING, "Aviso", "Selecciona un empleado.");
            return;
        }
        if (!puedeGestionarEmpleado(empSel)) {
            alerta(Alert.AlertType.WARNING, "Permiso denegado", "Un gerente no puede modificar a un gerente o administrador.");
            return;
        }

        Usuario uSel = cboUsuarioAsignado.getValue();
        if (uSel != null && !esAdministrador() && uSel.getRol() != Rol.EMPLEADO) {
            alerta(Alert.AlertType.WARNING, "Permiso denegado", "Solo un administrador puede asignar ese rol.");
            return;
        }

        Integer idU = uSel != null ? uSel.getId() : null;
        empSel.setNombre(txtNombreEmp.getText().trim());
        empSel.setIdUser(idU);
        if (empleadoDAO.actualizar(empSel)) {
            limpiarEmpleado(null);
            recargarTodo();
            alerta(Alert.AlertType.INFORMATION, "Éxito", "Empleado actualizado.");
        } else {
            alerta(Alert.AlertType.ERROR, "Error", "Ese usuario ya pertenece a otro empleado.");
        }
    }

    @FXML
    public void eliminarEmpleado(ActionEvent e) {
        if (empSel == null) {
            alerta(Alert.AlertType.WARNING, "Aviso", "Selecciona un empleado.");
            return;
        }
        if (!puedeGestionarEmpleado(empSel)) {
            alerta(Alert.AlertType.WARNING, "Permiso denegado", "Un gerente no puede eliminar a un gerente o administrador.");
            return;
        }
        if (empleadoDAO.eliminar(empSel.getRfc())) {
            limpiarEmpleado(null);
            recargarTodo();
            alerta(Alert.AlertType.INFORMATION, "Eliminado", "Empleado eliminado.");
        } else {
            alerta(Alert.AlertType.ERROR, "Error", "No se puede eliminar un empleado que ya registró ventas.");
        }
    }

    @FXML
    public void limpiarEmpleado(ActionEvent e) {
        empSel = null;
        txtRfc.setDisable(false);
        txtRfc.clear();
        txtNombreEmp.clear();
        cboUsuarioAsignado.setValue(null);
        tablaEmpleados.getSelectionModel().clearSelection();
        actualizarComboUsuarios(null);
    }

    // --- CRUD USUARIOS ---
    @FXML
    public void guardarUsuario(ActionEvent e) {
        if (txtUser.getText().trim().isEmpty() || txtPass.getText().trim().isEmpty() || cboRol.getValue() == null) {
            alerta(Alert.AlertType.WARNING, "Aviso", "Completa usuario, contraseña y rol.");
            return;
        }
        if (!esAdministrador() && cboRol.getValue() != Rol.EMPLEADO) {
            alerta(Alert.AlertType.WARNING, "Permiso denegado", "Un gerente solo puede crear cuentas de tipo EMPLEADO.");
            return;
        }
        if (usuarioDAO.guardar(new Usuario(0, txtUser.getText().trim(), txtPass.getText().trim(), cboRol.getValue()))) {
            limpiarUsuario(null);
            recargarTodo();
            alerta(Alert.AlertType.INFORMATION, "Éxito", "Usuario creado. Ahora puedes asignarlo en la pestaña Empleados.");
        } else {
            alerta(Alert.AlertType.ERROR, "Error", "El nombre de usuario ya existe.");
        }
    }

    @FXML
    public void actualizarUsuario(ActionEvent e) {
        if (userSel == null) {
            alerta(Alert.AlertType.WARNING, "Aviso", "Selecciona un usuario.");
            return;
        }
        if (!esAdministrador() && (userSel.getRol() != Rol.EMPLEADO || cboRol.getValue() != Rol.EMPLEADO)) {
            alerta(Alert.AlertType.WARNING, "Permiso denegado", "Un gerente solo puede modificar usuarios con rol EMPLEADO.");
            return;
        }
        long totalAdmins = todosUsuarios.stream().filter(u -> u.getRol() == Rol.ADMINISTRADOR).count();
        if (userSel.getRol() == Rol.ADMINISTRADOR && cboRol.getValue() != Rol.ADMINISTRADOR && totalAdmins <= 1) {
            alerta(Alert.AlertType.WARNING, "Bloqueado", "Debe existir al menos un administrador en el sistema.");
            return;
        }

        userSel.setUser(txtUser.getText().trim());
        userSel.setPass(txtPass.getText().trim());
        userSel.setRol(cboRol.getValue());
        if (usuarioDAO.actualizar(userSel)) {
            limpiarUsuario(null);
            recargarTodo();
            alerta(Alert.AlertType.INFORMATION, "Éxito", "Usuario actualizado.");
        }
    }

    @FXML
    public void eliminarUsuario(ActionEvent e) {
        if (userSel == null) {
            alerta(Alert.AlertType.WARNING, "Aviso", "Selecciona un usuario.");
            return;
        }
        if (!esAdministrador() && userSel.getRol() != Rol.EMPLEADO) {
            alerta(Alert.AlertType.WARNING, "Permiso denegado", "Un gerente solo puede eliminar usuarios con rol EMPLEADO.");
            return;
        }
        if (userSel.getId() == SesionActual.getInstancia().getUsuarioLogueado().getId()) {
            alerta(Alert.AlertType.WARNING, "Bloqueado", "No puedes eliminar tu propio usuario en sesión.");
            return;
        }
        long totalAdmins = todosUsuarios.stream().filter(u -> u.getRol() == Rol.ADMINISTRADOR).count();
        if (userSel.getRol() == Rol.ADMINISTRADOR && totalAdmins <= 1) {
            alerta(Alert.AlertType.WARNING, "Bloqueado", "No puedes eliminar al único administrador del sistema.");
            return;
        }
        if (usuarioDAO.eliminar(userSel.getId())) {
            limpiarUsuario(null);
            recargarTodo();
            alerta(Alert.AlertType.INFORMATION, "Eliminado", "Usuario eliminado.");
        }
    }

    @FXML
    public void limpiarUsuario(ActionEvent e) {
        userSel = null;
        txtUser.clear();
        txtPass.clear();
        cboRol.getSelectionModel().select(Rol.EMPLEADO);
        tablaUsuarios.getSelectionModel().clearSelection();
    }

    @FXML
    public void volverAVentas(ActionEvent e) {
        try {
            App.setRoot("ventas");
        } catch (IOException ex) {
            System.err.println(ex.getMessage());
        }
    }

    private void alerta(Alert.AlertType tipo, String t, String m) {
        Alert a = new Alert(tipo);
        a.setTitle(t);
        a.setHeaderText(null);
        a.setContentText(m);
        a.showAndWait();
    }
}