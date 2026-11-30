package com.cafeteria.dao;

import com.cafeteria.bd.ControladorBD;
import com.cafeteria.modelo.Producto;
import java.util.List;

public class ProductoDAO implements CrudDAO<Producto, Integer> {

    private final ControladorBD bd = ControladorBD.getInstancia();

    @Override
    public boolean guardar(Producto p) {
        String sql = "INSERT INTO Productos (nombre, categoria, descripcion, precio) VALUES (?, ?, ?, ?)";
        return bd.ejecutarActualizacion(sql, p.getNombre(), p.getCategoria(), p.getDescripcion(), p.getPrecio());
    }

    @Override
    public boolean actualizar(Producto p) {
        String sql = "UPDATE Productos SET nombre = ?, categoria = ?, descripcion = ?, precio = ? WHERE id = ?";
        return bd.ejecutarActualizacion(sql, p.getNombre(), p.getCategoria(), p.getDescripcion(), p.getPrecio(), p.getId());
    }

    @Override
    public boolean eliminar(Integer id) {
        return bd.ejecutarActualizacion("DELETE FROM Productos WHERE id = ?", id);
    }

    @Override
    public Producto buscarPorId(Integer id) {
        List<Producto> lista = bd.ejecutarConsulta("SELECT * FROM Productos WHERE id = ?",
                rs -> new Producto(rs.getInt("id"), rs.getString("nombre"), rs.getString("categoria"),
                        rs.getString("descripcion"), rs.getDouble("precio")), id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public List<Producto> listarTodos() {
        return bd.ejecutarConsulta("SELECT * FROM Productos ORDER BY categoria, nombre ASC",
                rs -> new Producto(rs.getInt("id"), rs.getString("nombre"), rs.getString("categoria"),
                        rs.getString("descripcion"), rs.getDouble("precio")));
    }
}