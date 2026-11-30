package com.cafeteria.bd;

import java.sql.ResultSet;
import java.sql.SQLException;

@FunctionalInterface
public interface MapeadorResultSet<T> {
    T mapear(ResultSet rs) throws SQLException;
}