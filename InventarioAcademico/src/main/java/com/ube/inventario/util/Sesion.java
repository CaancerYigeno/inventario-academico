package com.ube.inventario.util;

import com.ube.inventario.model.Usuario;

/**
 * Mantiene en memoria el usuario autenticado durante la sesion.
 * El rol almacenado aqui controla la visibilidad de los modulos en la UI.
 */
public final class Sesion {

    private static Usuario usuarioActual;

    private Sesion() { }

    public static void iniciar(Usuario u) { usuarioActual = u; }
    public static Usuario getUsuario() { return usuarioActual; }
    public static void cerrar() { usuarioActual = null; }
}
