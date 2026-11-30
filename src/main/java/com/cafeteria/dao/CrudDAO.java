package com.cafeteria.dao;

import java.util.List;

public interface CrudDAO<T, ID> {
    boolean guardar(T entidad);
    boolean actualizar(T entidad);
    boolean eliminar(ID id);
    T buscarPorId(ID id);
    List<T> listarTodos();
}