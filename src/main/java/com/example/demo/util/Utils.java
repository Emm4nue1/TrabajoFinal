package com.example.demo.util;

import com.example.demo.model.enviostate.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Utils {
    public static EnvioEstado crearEstadoDesdeNombre(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.isEmpty())
        return null;
        if (nombre.equalsIgnoreCase("EnAlmacen"))
            return new EnAlmacen();
        else if (nombre.equalsIgnoreCase("EnRuta"))
            return new EnRuta();
        else if (nombre.equalsIgnoreCase("Entregado"))
            return new Entregado();
        else if (nombre.equalsIgnoreCase("Generado"))
            return new Generado();

        else
            throw new IllegalArgumentException("nombre invalido de conversión: " + nombre);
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
        else if (estado instanceof Cancelado)
            return "CANCELADO";
        else if (estado instanceof Devuelto)
            return "DEVUELTO";
        else
            throw new IllegalArgumentException("Tipo de estado desconocido: " + estado.getClass().getSimpleName());
    }
}
