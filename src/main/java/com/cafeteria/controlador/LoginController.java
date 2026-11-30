package com.cafeteria.controlador;

import com.cafeteria.app.App;
import com.cafeteria.dao.EmpleadoDAO;
import com.cafeteria.dao.UsuarioDAO;
import com.cafeteria.modelo.Empleado;
import com.cafeteria.modelo.Usuario;
import com.cafeteria.seguridad.SesionActual;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();

    @FXML
    public void iniciarSesion(ActionEvent event) {
        String user = txtUsuario.getText().trim();
        String pass = txtPassword.getText().trim();

        if (user.isEmpty() || pass.isEmpty()) {
            lblError.setText("Ingresa tu usuario y contraseña.");
            return;
        }

        Usuario u = usuarioDAO.autenticar(user, pass);
        if (u == null) {
            lblError.setText("Credenciales incorrectas. Verifica tus datos.");
            return;
        }

        Empleado emp = empleadoDAO.buscarPorIdUsuario(u.getId());
        if (emp == null) {
            lblError.setText("Este usuario no tiene un empleado asignado (RFC).");
            return;
        }

        SesionActual.getInstancia().iniciarSesion(u, emp);
        try {
            App.setRoot("ventas");
        } catch (IOException e) {
            lblError.setText("Error al cargar el sistema: " + e.getMessage());
        }
    }
}