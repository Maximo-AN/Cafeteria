package com.cafeteria.modelo;

import com.cafeteria.seguridad.Rol;

public class Usuario {
    private int id;
    private String user;
    private String pass;
    private Rol rol;

    public Usuario() {}

    public Usuario(int id, String user, String pass, Rol rol) {
        this.id = id;
        this.user = user;
        this.pass = pass;
        this.rol = rol;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUser() { return user; }
    public void setUser(String user) { this.user = user; }

    public String getPass() { return pass; }
    public void setPass(String pass) { this.pass = pass; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    @Override
    public String toString() {
        return id + " - " + user + " (" + rol + ")";
    }
}