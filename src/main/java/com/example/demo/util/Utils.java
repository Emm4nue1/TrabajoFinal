package com.example.demo.util;

import com.example.demo.model.enviostate.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Utils {

    public static EnvioEstado crearEstadoDesdeNombre(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.isEmpty())
            return null;

        String nombreNormalizado = nombre.trim().toUpperCase();

        switch (nombreNormalizado) {
            case "ENALMACEN":
            case "EN_ALMACEN":
            case "EN ALMACEN":
                return new EnAlmacen();

            case "ENRUTA":
            case "EN_RUTA":
            case "EN RUTA":
                return new EnRuta();

            case "ENTREGADO":
                return new Entregado();

            case "GENERADO":
                return new Generado();

            case "CANCELADO":  // AGREGRADO
                return new Cancelado();

            case "DEVUELTO":  // AGREGRADO
                return new Devuelto();

            default:
                throw new IllegalArgumentException("Nombre inválido de conversión: " + nombre);
        }
    }

    public static String obtenerNombreDesdeEstado(EnvioEstado estado) {
        if (estado == null)
            throw new IllegalArgumentException("El estado no puede ser nulo");

        if (estado.getNombreEstado() != null)
            return estado.getNombreEstado();

        if (estado instanceof Generado)
            return "GENERADO";
        else if (estado instanceof EnAlmacen)
            return "ENALMACEN";
        else if (estado instanceof EnRuta)
            return "ENRUTA";
        else if (estado instanceof Entregado)
            return "ENTREGADO";
        else if (estado instanceof Cancelado)  // AGREGRADO
            return "CANCELADO";
        else if (estado instanceof Devuelto)  // AGREGRADO
            return "DEVUELTO";
        else
            throw new IllegalArgumentException("Tipo de estado desconocido: " + estado.getClass().getSimpleName());
    }
}