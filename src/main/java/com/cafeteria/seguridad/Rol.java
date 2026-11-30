package com.cafeteria.seguridad;

import java.util.EnumSet;
import java.util.Set;

public enum Rol {
    ADMINISTRADOR(EnumSet.allOf(Permiso.class)),
    GERENTE(EnumSet.of(
        Permiso.VENDER,
        Permiso.VER_PRODUCTOS,
        Permiso.GESTIONAR_PRODUCTOS,
        Permiso.GESTIONAR_EMPLEADOS,
        Permiso.VER_REPORTES,
        Permiso.CANCELAR_VENTAS
    )),
    EMPLEADO(EnumSet.of(
        Permiso.VENDER,
        Permiso.VER_PRODUCTOS
    ));

    private final Set<Permiso> permisos;

    Rol(Set<Permiso> permisos) {
        this.permisos = permisos;
    }

    public boolean tienePermiso(Permiso permiso) {
        return permisos.contains(permiso);
    }
}