package com.cafeteria.bd;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ControladorBD {

    private static ControladorBD instancia;
    private static final String CARPETA_DATOS = System.getProperty("user.home")
            + File.separator + "CafeteriaDatos";
    private static final String ARCHIVO_BD = CARPETA_DATOS
        + File.separator + "cafeteria.db";
    private static final String URL = "jdbc:sqlite:" + ARCHIVO_BD;
    private static final String CLASE_DRIVER = "org.sqlite.JDBC";
    

    private ControladorBD() {
        try {
            File dir = new File(CARPETA_DATOS);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            Class.forName(CLASE_DRIVER);
            System.out.println("[ControladorBD] SQLite listo en: " + ARCHIVO_BD);
        } catch (ClassNotFoundException e) {
            System.err.println("[ControladorBD] Error cargando driver SQLite: " + e.getMessage());
        }
    }

    public static synchronized ControladorBD getInstancia() {
        if (instancia == null) {
            instancia = new ControladorBD();
        }
        return instancia;
    }

    public Connection obtenerConexion() throws SQLException {
        Connection con = DriverManager.getConnection(URL);
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
        }
        return con;
    }

    public void inicializarBD() {
        String[] sentencias = {
            "CREATE TABLE IF NOT EXISTS Usuarios ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user TEXT NOT NULL UNIQUE, "
                + "pass TEXT NOT NULL, "
                + "rol TEXT NOT NULL CHECK (rol IN ('ADMINISTRADOR','GERENTE','EMPLEADO')))",
            "CREATE TABLE IF NOT EXISTS Empleados ("
                + "rfc TEXT PRIMARY KEY, "
                + "nombre TEXT NOT NULL, "
                + "id_user INTEGER UNIQUE, "
                + "FOREIGN KEY (id_user) REFERENCES Usuarios(id) ON DELETE SET NULL)",
            "CREATE TABLE IF NOT EXISTS Productos ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nombre TEXT NOT NULL, "
                + "categoria TEXT NOT NULL, "
                + "descripcion TEXT, "
                + "precio REAL NOT NULL CHECK (precio > 0))",
            "CREATE TABLE IF NOT EXISTS Ventas ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "productos TEXT NOT NULL, "
                + "id_emp TEXT NOT NULL, "
                + "cantidad INTEGER NOT NULL DEFAULT 1 CHECK (cantidad > 0), "
                + "subtotal REAL NOT NULL CHECK (subtotal >= 0), "
                + "propina REAL NOT NULL DEFAULT 0 CHECK (propina >= 0), "
                + "total REAL NOT NULL CHECK (total >= 0), "
                + "fecha_hora TEXT NOT NULL DEFAULT (datetime('now', 'localtime')), "
                + "FOREIGN KEY (id_emp) REFERENCES Empleados(rfc))"
        };

        try (Connection con = obtenerConexion(); Statement st = con.createStatement()) {
            for (String sql : sentencias) {
                st.execute(sql);
            }
            // Semilla inicial solo si no hay usuarios registrados
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Usuarios")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    st.execute("INSERT INTO Usuarios (id, user, pass, rol) VALUES "
                            + "(1,'admin','admin123','ADMINISTRADOR'),"
                            + "(2,'gerente','gerente123','GERENTE'),"
                            + "(3,'barista','barista123','EMPLEADO')");
                    st.execute("INSERT INTO Empleados (rfc, nombre, id_user) VALUES "
                            + "('ADMN000101AAA','Administrador Sistema',1),"
                            + "('GERE950512BBB','Sofía Morales (Gerente)',2),"
                            + "('BARI010820CCC','Diego Ramírez (Barista)',3)");
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Productos")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    st.execute("INSERT INTO Productos (nombre, categoria, descripcion, precio) VALUES "
                            + "('Espresso Doble','Café Caliente','Shot doble de grano arábica',45.00),"
                            + "('Capuchino Clásico','Café Caliente','Espresso con leche vaporizada',58.00),"
                            + "('Latte Vainilla','Café Caliente','Latte cremoso con vainilla',65.00),"
                            + "('Americano','Café Caliente','Café negro suave 12 oz',40.00),"
                            + "('Frappé Moka','Bebidas Frías','Café frío con chocolate y hielo',72.00),"
                            + "('Cold Brew','Bebidas Frías','Extracción en frío 16 horas',62.00),"
                            + "('Té Chai Helado','Bebidas Frías','Infusión especiada fría',64.00),"
                            + "('Croissant Mantequilla','Repostería','Hojaldre recién horneado',42.00),"
                            + "('Muffin Arándano','Repostería','Panqué con arándanos naturales',46.00),"
                            + "('Cheesecake Zarzamora','Repostería','Rebanada artesanal',68.00)");
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Ventas")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    st.execute("INSERT INTO Ventas (productos, id_emp, cantidad, subtotal, propina, total, fecha_hora) VALUES "
                            // Hoy (3 ventas)
                            + "('2x Capuchino Clásico, 1x Croissant Mantequilla', 'BARI010820CCC', 3, 158.00, 15.80, 173.80, date('now','localtime') || ' 08:30:00'),"
                            + "('1x Frappé Moka, 1x Cheesecake Zarzamora', 'BARI010820CCC', 2, 140.00, 21.00, 161.00, date('now','localtime') || ' 10:15:00'),"
                            + "('3x Americano, 2x Muffin Arándano', 'GERE950512BBB', 5, 212.00, 0.00, 212.00, date('now','localtime') || ' 11:45:00'),"
                            // Ayer (3 ventas)
                            + "('2x Latte Vainilla, 1x Muffin Arándano', 'BARI010820CCC', 3, 176.00, 17.60, 193.60, date('now','localtime','-1 day') || ' 18:40:00'),"
                            + "('1x Cold Brew, 1x Té Chai Helado, 2x Croissant Mantequilla', 'GERE950512BBB', 4, 210.00, 31.50, 241.50, date('now','localtime','-1 day') || ' 14:15:00'),"
                            + "('2x Espresso Doble', 'ADMN000101AAA', 2, 90.00, 9.00, 99.00, date('now','localtime','-1 day') || ' 09:20:00'),"
                            // Últimos 7 días (3 ventas)
                            + "('2x Frappé Moka, 2x Cheesecake Zarzamora', 'BARI010820CCC', 4, 280.00, 28.00, 308.00, date('now','localtime','-2 day') || ' 16:30:00'),"
                            + "('1x Capuchino Clásico, 1x Latte Vainilla', 'GERE950512BBB', 2, 123.00, 0.00, 123.00, date('now','localtime','-4 day') || ' 11:05:00'),"
                            + "('3x Té Chai Helado, 1x Croissant Mantequilla', 'BARI010820CCC', 4, 234.00, 35.10, 269.10, date('now','localtime','-6 day') || ' 19:10:00'),"
                            // Hace más de una semana (1 venta)
                            + "('4x Americano, 2x Espresso Doble, 2x Muffin Arándano', 'ADMN000101AAA', 8, 342.00, 34.20, 376.20, date('now','localtime','-12 day') || ' 10:00:00')");
                }
            }
        } catch (SQLException e) {
            System.err.println("[ControladorBD] Error al inicializar tablas: " + e.getMessage());
        }
    }

    public boolean ejecutarActualizacion(String sql, Object... parametros) {
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            asignarParametros(ps, parametros);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ControladorBD] Error en actualización: " + e.getMessage());
            return false;
        }
    }

    public int ejecutarInsercionConId(String sql, Object... parametros) {
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            asignarParametros(ps, parametros);
            if (ps.executeUpdate() > 0) {
                try (Statement st = con.createStatement();
                     ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("[ControladorBD] Error en inserción: " + e.getMessage());
        }
        return -1;
    }

    public <T> List<T> ejecutarConsulta(String sql, MapeadorResultSet<T> mapeador, Object... parametros) {
        List<T> resultados = new ArrayList<>();
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            asignarParametros(ps, parametros);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultados.add(mapeador.mapear(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[ControladorBD] Error en consulta: " + e.getMessage());
        }
        return resultados;
    }

    private void asignarParametros(PreparedStatement ps, Object... parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            ps.setObject(i + 1, parametros[i]);
        }
    }
}