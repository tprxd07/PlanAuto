package com.planauto.utils;

import com.planauto.model.Mecanico;
import com.planauto.model.Usuario;

public class SesionActual {
    private static Usuario usuario;
    private static Mecanico mecanico;

    private SesionActual() {}

    public static void iniciarSesionUsuario(Usuario u) {
        usuario = u;
        mecanico = null;
    }

    public static void iniciarSesionMecanico(Mecanico m) {
        mecanico = m;
        usuario = null;
    }

    public static void cerrarSesion() {
        usuario = null;
        mecanico = null;
    }

    public static boolean esMecanico() {
        return mecanico != null;
    }

    public static boolean esUsuario() {
        return usuario != null;
    }

    public static Usuario getUsuario() {
        return usuario;
    }

    public static Mecanico getMecanico() {
        return mecanico;
    }
}