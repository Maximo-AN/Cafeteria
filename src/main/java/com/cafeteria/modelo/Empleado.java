package com.cafeteria.modelo;

public class Empleado {
    private String rfc;
    private String nombre;
    private Integer idUser; // Nullable si el empleado aún no tiene cuenta de acceso

    public Empleado() {}

    public Empleado(String rfc, String nombre, Integer idUser) {
        this.rfc = rfc;
        this.nombre = nombre;
        this.idUser = idUser;
    }

    public String getRfc() { return rfc; }
    public void setRfc(String rfc) { this.rfc = rfc; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Integer getIdUser() { return idUser; }
    public void setIdUser(Integer idUser) { this.idUser = idUser; }

    @Override
    public String toString() {
        return rfc + " - " + nombre;
    }
}