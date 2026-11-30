package com.cafeteria.modelo;

public class Venta {
    private int id;
    private int idProd;
    private String idEmp; // RFC del empleado
    private int cantidad;
    private double subtotal;
    private double propina;
    private double total;
    private String fechaHora;

    // Atributos auxiliares para visualización en tablas JavaFX
    private String nombreProducto;
    private double precioUnitario;

    public Venta() {}

    public Venta(int id, int idProd, String idEmp, int cantidad,
                 double subtotal, double propina, double total, String fechaHora) {
        this.id = id;
        this.idProd = idProd;
        this.idEmp = idEmp;
        this.cantidad = cantidad;
        this.subtotal = subtotal;
        this.propina = propina;
        this.total = total;
        this.fechaHora = fechaHora;
    }

    public void recalcularTotales() {
        this.subtotal = Math.round((this.precioUnitario * this.cantidad) * 100.0) / 100.0;
        this.total = Math.round((this.subtotal + this.propina) * 100.0) / 100.0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdProd() { return idProd; }
    public void setIdProd(int idProd) { this.idProd = idProd; }

    public String getIdEmp() { return idEmp; }
    public void setIdEmp(String idEmp) { this.idEmp = idEmp; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getPropina() { return propina; }
    public void setPropina(double propina) { this.propina = propina; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getFechaHora() { return fechaHora; }
    public void setFechaHora(String fechaHora) { this.fechaHora = fechaHora; }

    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }
}