PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS Usuarios (
    id      INTEGER PRIMARY KEY AUTOINCREMENT,
    user    TEXT NOT NULL UNIQUE,
    pass    TEXT NOT NULL,
    rol     TEXT NOT NULL CHECK (rol IN ('ADMINISTRADOR', 'GERENTE', 'EMPLEADO'))
);

CREATE TABLE IF NOT EXISTS Empleados (
    rfc     TEXT PRIMARY KEY,
    nombre  TEXT NOT NULL,
    id_user INTEGER UNIQUE,
    FOREIGN KEY (id_user) REFERENCES Usuarios(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS Productos (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre      TEXT NOT NULL,
    categoria   TEXT NOT NULL,
    descripcion TEXT,
    precio      REAL NOT NULL CHECK (precio > 0)
);

CREATE TABLE IF NOT EXISTS Ventas (
    id_venta INTEGER PRIMARY KEY AUTOINCREMENT,
    productos TEXT NOT NULL,           -- Ej: "2x Muffin Arándano, 1x Té Chai Helado"
    cantidad_total INTEGER NOT NULL,   -- Ej: 3
    rfc_empleado TEXT NOT NULL,
    subtotal REAL NOT NULL,
    propina REAL NOT NULL,
    total REAL NOT NULL,
    fecha_hora TEXT NOT NULL,
    FOREIGN KEY (rfc_empleado) REFERENCES Empleados(rfc)
);

-- Usuarios iniciales (Permisos fijos por Rol)
INSERT OR IGNORE INTO Usuarios (id, user, pass, rol) VALUES
(1, 'admin',   'admin123',   'ADMINISTRADOR'),
(2, 'gerente', 'gerente123', 'GERENTE'),
(3, 'barista', 'barista123', 'EMPLEADO');

-- Empleados vinculados a cada usuario
INSERT OR IGNORE INTO Empleados (rfc, nombre, id_user) VALUES
('ADMN000101AAA', 'Administrador Sistema', 1),
('GERE950512BBB', 'Sofía Morales (Gerente)', 2),
('BARI010820CCC', 'Diego Ramírez (Barista)', 3);

-- Menú inicial de cafetería
INSERT OR IGNORE INTO Productos (id, nombre, categoria, descripcion, precio) VALUES
(1, 'Espresso Doble',   'Café Caliente', 'Shot doble de café de grano arábica', 45.00),
(2, 'Capuchino Clásico','Café Caliente', 'Espresso con leche vaporizada y espuma', 58.00),
(3, 'Latte Vainilla',   'Café Caliente', 'Latte cremoso con jarabe de vainilla', 65.00),
(4, 'Americano',        'Café Caliente', 'Café negro de extracción suave 12 oz', 40.00),
(5, 'Frappé Moka',      'Bebidas Frías', 'Café frío mezclado con chocolate y hielo', 72.00),
(6, 'Cold Brew',        'Bebidas Frías', 'Extracción en frío 16 horas con hielo', 62.00),
(7, 'Té Chai Helado',   'Bebidas Frías', 'Infusión especiada con leche fría', 64.00),
(8, 'Croissant Mantequilla', 'Repostería', 'Hojaldre horneado del día', 42.00),
(9, 'Muffin Arándano',  'Repostería',    'Panqué suave con arándanos naturales', 46.00),
(10,'Cheesecake Zarzamora', 'Repostería','Rebanada de pay de queso artesanal', 68.00);