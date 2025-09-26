-- Migración V1: Esquema inicial del sistema de clasificados
-- Crea las tablas principales: usuario, categoria, clasificado

-- Crear tipos ENUM
CREATE TYPE rol_enum AS ENUM ('VENDEDOR', 'ADMIN');
CREATE TYPE estado_clasificado_enum AS ENUM ('ACTIVO', 'VENDIDO', 'PENDIENTE_A_CONFIRMAR', 'DESACTIVADO');

-- Tabla usuario
CREATE TABLE usuario (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    correo VARCHAR(255) UNIQUE NOT NULL,
    contraseña_hash VARCHAR(255) NOT NULL,
    telefono VARCHAR(20),
    nombre_usuario VARCHAR(50) UNIQUE NOT NULL,
    rol rol_enum NOT NULL DEFAULT 'VENDEDOR',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Tabla categoria
CREATE TABLE categoria (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Tabla clasificado
CREATE TABLE clasificado (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT NOT NULL,
    precio_decimal DECIMAL(12,2) NOT NULL,
    moneda VARCHAR(3) NOT NULL DEFAULT 'ARS' CHECK (moneda = 'ARS'),
    imagen_url VARCHAR(500),
    estado estado_clasificado_enum NOT NULL DEFAULT 'PENDIENTE_A_CONFIRMAR',
    categoria_id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP WITH TIME ZONE NULL,
    
    -- Foreign keys
    CONSTRAINT fk_clasificado_categoria 
        FOREIGN KEY (categoria_id) REFERENCES categoria(id) ON DELETE RESTRICT,
    CONSTRAINT fk_clasificado_usuario 
        FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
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

-- Índice compuesto para consultas frecuentes
CREATE INDEX idx_clasificado_estado_activo ON clasificado(estado, created_at DESC) 
    WHERE estado = 'ACTIVO' AND deleted_at IS NULL;

-- Función para actualizar updated_at automáticamente
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Triggers para actualizar updated_at
CREATE TRIGGER update_usuario_updated_at 
    BEFORE UPDATE ON usuario 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_categoria_updated_at 
    BEFORE UPDATE ON categoria 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_clasificado_updated_at 
    BEFORE UPDATE ON clasificado 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
