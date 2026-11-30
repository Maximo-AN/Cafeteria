package com.cafeteria.dao;

import com.cafeteria.bd.ControladorBD;
import com.cafeteria.modelo.Usuario;
import com.cafeteria.seguridad.Rol;
import java.util.List;

public class UsuarioDAO implements CrudDAO<Usuario, Integer> {

    private final ControladorBD bd = ControladorBD.getInstancia();

    @Override
    public boolean guardar(Usuario u) {
        String sql = "INSERT INTO Usuarios (user, pass, rol) VALUES (?, ?, ?)";
        return bd.ejecutarActualizacion(sql, u.getUser(), u.getPass(), u.getRol().name());
    }

    @Override
    public boolean actualizar(Usuario u) {
        String sql = "UPDATE Usuarios SET user = ?, pass = ?, rol = ? WHERE id = ?";
        return bd.ejecutarActualizacion(sql, u.getUser(), u.getPass(), u.getRol().name(), u.getId());
    }

    @Override
    public boolean eliminar(Integer id) {
        return bd.ejecutarActualizacion("DELETE FROM Usuarios WHERE id = ?", id);
    }

    @Override
    public Usuario buscarPorId(Integer id) {
        List<Usuario> lista = bd.ejecutarConsulta("SELECT * FROM Usuarios WHERE id = ?",
                rs -> new Usuario(rs.getInt("id"), rs.getString("user"), rs.getString("pass"), Rol.valueOf(rs.getString("rol"))),
                id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public List<Usuario> listarTodos() {
        return bd.ejecutarConsulta("SELECT * FROM Usuarios ORDER BY id ASC",
                rs -> new Usuario(rs.getInt("id"), rs.getString("user"), rs.getString("pass"), Rol.valueOf(rs.getString("rol"))));
    }

    public Usuario autenticar(String user, String pass) {
        String sql = "SELECT * FROM Usuarios WHERE user = ? AND pass = ?";
        List<Usuario> lista = bd.ejecutarConsulta(sql,
                rs -> new Usuario(rs.getInt("id"), rs.getString("user"), rs.getString("pass"), Rol.valueOf(rs.getString("rol"))),
                user, pass);
        return lista.isEmpty() ? null : lista.get(0);
    }
}