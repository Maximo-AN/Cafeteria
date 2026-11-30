package com.cafeteria.dao;

import com.cafeteria.bd.ControladorBD;
import com.cafeteria.modelo.Venta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class VentaDAO implements CrudDAO<Venta, Integer> {

    private final ControladorBD bd = ControladorBD.getInstancia();

    @Override
    public boolean guardar(Venta v) {
        String sql = "INSERT INTO Ventas (productos, id_emp, cantidad, subtotal, propina, total) VALUES (?, ?, ?, ?, ?, ?)";
        return bd.ejecutarActualizacion(sql,
                v.getNombreProducto(),
                v.getIdEmp(),
                v.getCantidad(),
                v.getSubtotal(),
                v.getPropina(),
                v.getTotal());
    }

    public boolean registrarCarrito(List<Venta> carrito) {
        String sql = "INSERT INTO Ventas (id_prod, id_emp, cantidad, subtotal, propina, total) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = bd.obtenerConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                for (Venta v : carrito) {
                    ps.setInt(1, v.getIdProd());
                    ps.setString(2, v.getIdEmp());
                    ps.setInt(3, v.getCantidad());
                    ps.setDouble(4, v.getSubtotal());
                    ps.setDouble(5, v.getPropina());
                    ps.setDouble(6, v.getTotal());
                    ps.executeUpdate();
                }
                con.commit();
                return true;
            } catch (SQLException ex) {
                con.rollback();
                System.err.println("[VentaDAO] Rollback aplicado: " + ex.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.err.println("[VentaDAO] Error de conexión: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean actualizar(Venta v) {
        String sql = "UPDATE Ventas SET cantidad = ?, subtotal = ?, propina = ?, total = ? WHERE id = ?";
        return bd.ejecutarActualizacion(sql, v.getCantidad(), v.getSubtotal(), v.getPropina(), v.getTotal(), v.getId());
    }

    @Override
    public boolean eliminar(Integer id) {
        return bd.ejecutarActualizacion("DELETE FROM Ventas WHERE id = ?", id);
    }

    @Override
    public Venta buscarPorId(Integer id) {
        String sql = "SELECT v.*, p.nombre AS nombre_prod, p.precio AS precio_u "
                + "FROM Ventas v INNER JOIN Productos p ON v.id_prod = p.id WHERE v.id = ?";
        List<Venta> lista = bd.ejecutarConsulta(sql, rs -> mapearVenta(rs), id);
        return lista.isEmpty() ? null : lista.get(0);
    }
    
    @Override
    public List<Venta> listarTodos() {
        String sql = "SELECT id, productos, id_emp, cantidad, subtotal, propina, total, fecha_hora "
                + "FROM Ventas ORDER BY id DESC";
        return bd.ejecutarConsulta(sql, rs -> {
            Venta v = new Venta();
            v.setId(rs.getInt("id"));
            v.setNombreProducto(rs.getString("productos"));
            v.setIdEmp(rs.getString("id_emp"));
            v.setCantidad(rs.getInt("cantidad"));
            v.setSubtotal(rs.getDouble("subtotal"));
            v.setPropina(rs.getDouble("propina"));
            v.setTotal(rs.getDouble("total"));
            v.setFechaHora(rs.getString("fecha_hora"));
            return v;
        });
    }

    private Venta mapearVenta(java.sql.ResultSet rs) throws SQLException {
        Venta v = new Venta(
                rs.getInt("id"),
                rs.getInt("id_prod"),
                rs.getString("id_emp"),
                rs.getInt("cantidad"),
                rs.getDouble("subtotal"),
                rs.getDouble("propina"),
                rs.getDouble("total"),
                rs.getString("fecha_hora")
        );
        v.setNombreProducto(rs.getString("nombre_prod"));
        v.setPrecioUnitario(rs.getDouble("precio_u"));
        return v;
    }
}