-- Schema para H2 en tests
-- Crear tablas sin ENUMs (usar VARCHAR)

-- Tabla usuario
CREATE TABLE usuario (
    id UUID PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    correo VARCHAR(255) UNIQUE NOT NULL,
    contraseña_hash VARCHAR(255) NOT NULL,
    telefono VARCHAR(20),
    nombre_usuario VARCHAR(50) UNIQUE NOT NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'VENDEDOR',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla categoria
CREATE TABLE categoria (
    id UUID PRIMARY KEY,
    nombre VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla clasificado
CREATE TABLE clasificado (
    id UUID PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT NOT NULL,
    precio_decimal DECIMAL(12,2) NOT NULL,
    moneda VARCHAR(3) NOT NULL DEFAULT 'ARS',
    imagen_url VARCHAR(500),
    estado VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE_A_CONFIRMAR',
    categoria_id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    
    -- Foreign keys
    FOREIGN KEY (categoria_id) REFERENCES categoria(id),
    FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

-- Índices para optimización de consultas
CREATE INDEX idx_usuario_correo ON usuario(correo);
CREATE INDEX idx_usuario_nombre_usuario ON usuario(nombre_usuario);
CREATE INDEX idx_categoria_nombre ON categoria(nombre);
CREATE INDEX idx_clasificado_estado ON clasificado(estado);
CREATE INDEX idx_clasificado_categoria_id ON clasificado(categoria_id);
CREATE INDEX idx_clasificado_usuario_id ON clasificado(usuario_id);
CREATE INDEX idx_clasificado_precio ON clasificado(precio_decimal);
CREATE INDEX idx_clasificado_deleted_at ON clasificado(deleted_at);
