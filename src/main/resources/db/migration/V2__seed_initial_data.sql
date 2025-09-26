-- Migración V2: Datos iniciales del sistema de clasificados
-- Inserta categorías de ejemplo y un usuario administrador inicial

-- Insertar categorías de ejemplo
INSERT INTO categoria (nombre) VALUES 
    ('Electrodomésticos'),
    ('Vehículos'),
    ('Hogar y Jardín'),
    ('Electrónicos'),
    ('Ropa y Accesorios'),
    ('Deportes y Fitness'),
    ('Libros y Música'),
    ('Mascotas'),
    ('Servicios'),
    ('Otros');

-- Insertar usuario administrador inicial
-- Contraseña: "admin123" (hash con BCrypt)
INSERT INTO usuario (nombre, apellido, correo, contraseña_hash, telefono, nombre_usuario, rol) VALUES 
    ('Admin', 'Sistema', 'admin@classiclick.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '+54 9 11 1234-5678', 'admin', 'ADMIN');

-- Insertar algunos clasificados de ejemplo (opcional para desarrollo)
INSERT INTO clasificado (nombre, descripcion, precio_decimal, categoria_id, usuario_id, estado) VALUES 
    (
        'iPhone 13 Pro Max 256GB',
        'iPhone 13 Pro Max en excelente estado, 256GB de almacenamiento, color azul sierra. Incluye cargador original y funda. Sin rayones ni golpes.',
        450000.00,
        (SELECT id FROM categoria WHERE nombre = 'Electrónicos'),
        (SELECT id FROM usuario WHERE nombre_usuario = 'admin'),
        'ACTIVO'
    ),
    (
        'Samsung Smart TV 55" 4K',
        'Televisor Samsung 55 pulgadas, resolución 4K UHD, Smart TV con aplicaciones integradas. Perfecto estado, poco uso.',
        380000.00,
        (SELECT id FROM categoria WHERE nombre = 'Electrodomésticos'),
        (SELECT id FROM usuario WHERE nombre_usuario = 'admin'),
        'ACTIVO'
    ),
    (
        'Honda Civic 2019',
        'Honda Civic 2019, 1.8L, automático, 45.000 km, único dueño, service al día. Color blanco, impecable estado.',
        8500000.00,
        (SELECT id FROM categoria WHERE nombre = 'Vehículos'),
        (SELECT id FROM usuario WHERE nombre_usuario = 'admin'),
        'ACTIVO'
    ),
    (
        'Sofá 3 cuerpos chenille',
        'Sofá de 3 cuerpos, tela chenille gris, muy cómodo. Ideal para sala de estar. Buen estado general.',
        120000.00,
        (SELECT id FROM categoria WHERE nombre = 'Hogar y Jardín'),
        (SELECT id FROM usuario WHERE nombre_usuario = 'admin'),
        'ACTIVO'
    ),
    (
        'Bicicleta de montaña Trek',
        'Bicicleta de montaña Trek, 21 velocidades, frenos de disco, suspensión delantera. Ideal para senderos y ciudad.',
        180000.00,
        (SELECT id FROM categoria WHERE nombre = 'Deportes y Fitness'),
        (SELECT id FROM usuario WHERE nombre_usuario = 'admin'),
        'ACTIVO'
    );
