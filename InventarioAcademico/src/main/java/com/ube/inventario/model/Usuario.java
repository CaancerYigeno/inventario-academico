package com.ube.inventario.model;

/**
 * DTO que representa un usuario autenticado. El rol se mantiene en memoria
 * durante la sesion y controla la visibilidad de los modulos.
 */
public class Usuario {

    private final int id;
    private final String username;
    private final String nombre;
    private final Rol rol;

    public Usuario(int id, String username, String nombre, Rol rol) {
        this.id = id;
        this.username = username;
        this.nombre = nombre;
        this.rol = rol;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getNombre() { return nombre; }
    public Rol getRol() { return rol; }

    @Override
    public String toString() {
        return nombre + " (" + rol + ")";
    }
}
