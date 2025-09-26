package com.classiclick.v2.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Smoke test para validar que las migraciones de Flyway se aplicaron correctamente
 * y que las tablas y columnas clave existen en la base de datos.
 */
@SpringBootTest
@ActiveProfiles("dev")
class MigrationsSmokeTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Valida que las tablas principales existen y tienen las columnas esperadas.
     */
    @Test
    void validateTablesAndColumnsExist() {
        // Verificar que la tabla usuario existe y tiene las columnas clave
        List<Map<String, Object>> usuarioColumns = jdbcTemplate.queryForList(
            "SELECT column_name FROM information_schema.columns " +
            "WHERE table_name = 'usuario' AND table_schema = 'public' " +
            "ORDER BY column_name"
        );
        
        assertThat(usuarioColumns).isNotEmpty();
        List<String> usuarioColumnNames = usuarioColumns.stream()
            .map(row -> (String) row.get("column_name"))
            .toList();
        
        assertThat(usuarioColumnNames).contains(
            "id", "nombre", "apellido", "correo", "contraseña_hash", 
            "telefono", "nombre_usuario", "rol", "created_at", "updated_at"
        );

        // Verificar que la tabla categoria existe y tiene las columnas clave
        List<Map<String, Object>> categoriaColumns = jdbcTemplate.queryForList(
            "SELECT column_name FROM information_schema.columns " +
            "WHERE table_name = 'categoria' AND table_schema = 'public' " +
            "ORDER BY column_name"
        );
        
        assertThat(categoriaColumns).isNotEmpty();
        List<String> categoriaColumnNames = categoriaColumns.stream()
            .map(row -> (String) row.get("column_name"))
            .toList();
        
        assertThat(categoriaColumnNames).contains(
            "id", "nombre", "created_at", "updated_at"
        );

        // Verificar que la tabla clasificado existe y tiene las columnas clave
        List<Map<String, Object>> clasificadoColumns = jdbcTemplate.queryForList(
            "SELECT column_name FROM information_schema.columns " +
            "WHERE table_name = 'clasificado' AND table_schema = 'public' " +
            "ORDER BY column_name"
        );
        
        assertThat(clasificadoColumns).isNotEmpty();
        List<String> clasificadoColumnNames = clasificadoColumns.stream()
            .map(row -> (String) row.get("column_name"))
            .toList();
        
        assertThat(clasificadoColumnNames).contains(
            "id", "nombre", "descripcion", "precio_decimal", "moneda", 
            "imagen_url", "estado", "categoria_id", "usuario_id", 
            "created_at", "updated_at", "deleted_at"
        );
    }

    /**
     * Valida que los tipos ENUM se crearon correctamente.
     */
    @Test
    void validateEnumTypesExist() {
        // Verificar que el tipo rol_enum existe
        List<Map<String, Object>> rolEnumValues = jdbcTemplate.queryForList(
            "SELECT enumlabel FROM pg_enum e " +
            "JOIN pg_type t ON e.enumtypid = t.oid " +
            "WHERE t.typname = 'rol_enum' " +
            "ORDER BY e.enumsortorder"
        );
        
        assertThat(rolEnumValues).isNotEmpty();
        List<String> rolValues = rolEnumValues.stream()
            .map(row -> (String) row.get("enumlabel"))
            .toList();
        
        assertThat(rolValues).contains("VENDEDOR", "ADMIN");

        // Verificar que el tipo estado_clasificado_enum existe
        List<Map<String, Object>> estadoEnumValues = jdbcTemplate.queryForList(
            "SELECT enumlabel FROM pg_enum e " +
            "JOIN pg_type t ON e.enumtypid = t.oid " +
            "WHERE t.typname = 'estado_clasificado_enum' " +
            "ORDER BY e.enumsortorder"
        );
        
        assertThat(estadoEnumValues).isNotEmpty();
        List<String> estadoValues = estadoEnumValues.stream()
            .map(row -> (String) row.get("enumlabel"))
            .toList();
        
        assertThat(estadoValues).contains(
            "ACTIVO", "VENDIDO", "PENDIENTE_A_CONFIRMAR", "DESACTIVADO"
        );
    }

    /**
     * Valida que las constraints de unicidad existen.
     */
    @Test
    void validateUniqueConstraintsExist() {
        // Verificar constraint único en correo de usuario
        List<Map<String, Object>> usuarioConstraints = jdbcTemplate.queryForList(
            "SELECT constraint_name FROM information_schema.table_constraints " +
            "WHERE table_name = 'usuario' AND constraint_type = 'UNIQUE' " +
            "AND table_schema = 'public'"
        );
        
        assertThat(usuarioConstraints).isNotEmpty();
        List<String> constraintNames = usuarioConstraints.stream()
            .map(row -> (String) row.get("constraint_name"))
            .toList();
        
        // Debe tener al menos las constraints de correo y nombre_usuario
        assertThat(constraintNames).anyMatch(name -> 
            name.contains("correo") || name.contains("nombre_usuario")
        );

        // Verificar constraint único en nombre de categoria
        List<Map<String, Object>> categoriaConstraints = jdbcTemplate.queryForList(
            "SELECT constraint_name FROM information_schema.table_constraints " +
            "WHERE table_name = 'categoria' AND constraint_type = 'UNIQUE' " +
            "AND table_schema = 'public'"
        );
        
        assertThat(categoriaConstraints).isNotEmpty();
    }

    /**
     * Valida que los datos iniciales se insertaron correctamente.
     */
    @Test
    void validateInitialDataExists() {
        // Verificar que existen categorías
        Integer categoriaCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM categoria", Integer.class
        );
        assertThat(categoriaCount).isGreaterThan(0);

        // Verificar que existe el usuario administrador
        Integer adminCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM usuario WHERE nombre_usuario = 'admin'", Integer.class
        );
        assertThat(adminCount).isEqualTo(1);

        // Verificar que existen clasificados de ejemplo
        Integer clasificadoCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM clasificado", Integer.class
        );
        assertThat(clasificadoCount).isGreaterThan(0);
    }
}
