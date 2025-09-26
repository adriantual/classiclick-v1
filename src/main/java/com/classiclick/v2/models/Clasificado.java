package com.classiclick.v2.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Entidad Clasificado que representa los anuncios del sistema.
 * Mapea la tabla 'clasificado' de la base de datos.
 */
@Entity
@Table(name = "clasificado")
public class Clasificado {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @NotBlank(message = "El nombre del clasificado es obligatorio")
    @Size(max = 200, message = "El nombre no puede exceder 200 caracteres")
    @Column(name = "nombre", nullable = false, length = 200)
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
    @Column(name = "precio_decimal", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioDecimal;

    @NotBlank(message = "La moneda es obligatoria")
    @Size(max = 3, message = "La moneda no puede exceder 3 caracteres")
    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda = "ARS";

    @Size(max = 500, message = "La URL de la imagen no puede exceder 500 caracteres")
    @Column(name = "imagen_url", length = 500)
    private String imagenUrl;

    @NotNull(message = "El estado es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, columnDefinition = "estado_clasificado_enum")
    private EstadoClasificado estado = EstadoClasificado.PENDIENTE_A_CONFIRMAR;

    @NotNull(message = "La categoría es obligatoria")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false, foreignKey = @ForeignKey(name = "fk_clasificado_categoria"))
    private Categoria categoria;

    @NotNull(message = "El usuario es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false, foreignKey = @ForeignKey(name = "fk_clasificado_usuario"))
    private Usuario usuario;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;

    @Column(name = "deleted_at")
    private ZonedDateTime deletedAt;

    // Constructores
    public Clasificado() {
    }

    public Clasificado(String nombre, String descripcion, BigDecimal precioDecimal, 
                       String moneda, Categoria categoria, Usuario usuario) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioDecimal = precioDecimal;
        this.moneda = moneda;
        this.categoria = categoria;
        this.usuario = usuario;
    }

    // Getters y Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecioDecimal() {
        return precioDecimal;
    }

    public void setPrecioDecimal(BigDecimal precioDecimal) {
        this.precioDecimal = precioDecimal;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public EstadoClasificado getEstado() {
        return estado;
    }

    public void setEstado(EstadoClasificado estado) {
        this.estado = estado;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(ZonedDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public ZonedDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(ZonedDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public ZonedDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(ZonedDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    // Métodos de utilidad
    public boolean estaActivo() {
        return EstadoClasificado.ACTIVO.equals(this.estado);
    }

    public boolean estaVendido() {
        return EstadoClasificado.VENDIDO.equals(this.estado);
    }

    public boolean estaPendiente() {
        return EstadoClasificado.PENDIENTE_A_CONFIRMAR.equals(this.estado);
    }

    public boolean estaDesactivado() {
        return EstadoClasificado.DESACTIVADO.equals(this.estado);
    }

    public boolean estaEliminado() {
        return deletedAt != null;
    }

    public boolean esVisiblePublicamente() {
        return estaActivo() && !estaEliminado();
    }

    public String getPrecioFormateado() {
        return String.format("$%,.2f %s", precioDecimal, moneda);
    }

    public void marcarComoVendido() {
        this.estado = EstadoClasificado.VENDIDO;
    }

    public void desactivar() {
        this.estado = EstadoClasificado.DESACTIVADO;
    }

    public void activar() {
        this.estado = EstadoClasificado.ACTIVO;
    }

    public void eliminarLogicamente() {
        this.deletedAt = ZonedDateTime.now();
    }

    public void restaurar() {
        this.deletedAt = null;
    }

    @Override
    public String toString() {
        return "Clasificado{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", precioDecimal=" + precioDecimal +
                ", moneda='" + moneda + '\'' +
                ", estado=" + estado +
                ", categoria=" + (categoria != null ? categoria.getNombre() : null) +
                ", usuario=" + (usuario != null ? usuario.getNombreUsuario() : null) +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", deletedAt=" + deletedAt +
                '}';
    }
}
