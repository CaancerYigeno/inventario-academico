package com.ube.inventario.model;

import java.time.LocalDate;

/**
 * DTO que representa un articulo del inventario academico.
 */
public class Articulo {

    private int id;
    private String codigo;
    private String nombre;
    private String categoria;     // nombre de la categoria (desde la vista)
    private int idCategoria;      // id para insertar/actualizar
    private int cantidad;
    private int stockMinimo;
    private String estado;        // DISPONIBLE, EN_USO, BAJA
    private LocalDate fechaRegistro;

    public Articulo() { }

    public Articulo(int id, String codigo, String nombre, String categoria,
                    int cantidad, int stockMinimo, String estado,
                    LocalDate fechaRegistro) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.cantidad = cantidad;
        this.stockMinimo = stockMinimo;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
    }

    /** Decision de negocio: el articulo esta bajo el stock minimo. */
    public boolean enAlerta() {
        return cantidad <= stockMinimo;
    }

    // Getters y setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public int getIdCategoria() { return idCategoria; }
    public void setIdCategoria(int idCategoria) { this.idCategoria = idCategoria; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
