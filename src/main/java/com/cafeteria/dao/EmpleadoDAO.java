package com.cafeteria.dao;

import com.cafeteria.bd.ControladorBD;
import com.cafeteria.modelo.Empleado;
import java.util.List;

public class EmpleadoDAO implements CrudDAO<Empleado, String> {

    private final ControladorBD bd = ControladorBD.getInstancia();

    @Override
    public boolean guardar(Empleado e) {
        String sql = "INSERT INTO Empleados (rfc, nombre, id_user) VALUES (?, ?, ?)";
        return bd.ejecutarActualizacion(sql, e.getRfc(), e.getNombre(), e.getIdUser());
    }

    @Override
    public boolean actualizar(Empleado e) {
        String sql = "UPDATE Empleados SET nombre = ?, id_user = ? WHERE rfc = ?";
        return bd.ejecutarActualizacion(sql, e.getNombre(), e.getIdUser(), e.getRfc());
    }

    @Override
    public boolean eliminar(String rfc) {
        return bd.ejecutarActualizacion("DELETE FROM Empleados WHERE rfc = ?", rfc);
    }

    @Override
    public Empleado buscarPorId(String rfc) {
        List<Empleado> lista = bd.ejecutarConsulta("SELECT * FROM Empleados WHERE rfc = ?",
                rs -> {
                    int idU = rs.getInt("id_user");
                    return new Empleado(rs.getString("rfc"), rs.getString("nombre"), rs.wasNull() ? null : idU);
                }, rfc);
        return lista.isEmpty() ? null : lista.get(0);
    }

    public Empleado buscarPorIdUsuario(int idUser) {
        List<Empleado> lista = bd.ejecutarConsulta("SELECT * FROM Empleados WHERE id_user = ?",
                rs -> new Empleado(rs.getString("rfc"), rs.getString("nombre"), rs.getInt("id_user")),
                idUser);
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public List<Empleado> listarTodos() {
        return bd.ejecutarConsulta("SELECT * FROM Empleados ORDER BY nombre ASC",
                rs -> {
                    int idU = rs.getInt("id_user");
                    return new Empleado(rs.getString("rfc"), rs.getString("nombre"), rs.wasNull() ? null : idU);
                });
    }
}