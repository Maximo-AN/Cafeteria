package com.cafeteria.modelo;

public class Producto {
    private int id;
    private String nombre;
    private String categoria;
    private String descripcion;
    private double precio;

    public Producto() {}

    public Producto(int id, String nombre, String categoria, String descripcion, double precio) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.precio = precio;
    }

    // Método definido en el diagrama de clases: calcula el subtotal para N unidades
    public double venta(int cantidad) {
        if (cantidad <= 0 || precio <= 0) {
            return 0.0;
        }
        return Math.round((precio * cantidad) * 100.0) / 100.0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    @Override
    public String toString() {
        return nombre + " ($" + String.format("%.2f", precio) + ")";
    }
}