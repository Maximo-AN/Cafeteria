package com.cafeteria.seguridad;

import com.cafeteria.modelo.Empleado;
import com.cafeteria.modelo.Usuario;

public class SesionActual {

    private static SesionActual instancia;
    private Usuario usuarioLogueado;
    private Empleado empleadoLogueado;

    private SesionActual() {}

    public static synchronized SesionActual getInstancia() {
        if (instancia == null) {
            instancia = new SesionActual();
        }
        return instancia;
    }

    public void iniciarSesion(Usuario usuario, Empleado empleado) {
        this.usuarioLogueado = usuario;
        this.empleadoLogueado = empleado;
    }

    public void cerrarSesion() {
        this.usuarioLogueado = null;
        this.empleadoLogueado = null;
    }

    public Usuario getUsuarioLogueado() {
        return usuarioLogueado;
    }

    public Empleado getEmpleadoLogueado() {
        return empleadoLogueado;
    }

    public boolean tienePermiso(Permiso permiso) {
        if (usuarioLogueado == null || usuarioLogueado.getRol() == null) {
            return false;
        }
        return usuarioLogueado.getRol().tienePermiso(permiso);
    }
}