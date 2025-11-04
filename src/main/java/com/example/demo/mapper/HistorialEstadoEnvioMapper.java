package com.example.demo.mapper;

import com.example.demo.dto.HistorialEstadoEnvioDTO;
import com.example.demo.model.HistorialEstadoEnvio;

import java.time.LocalDateTime;

/**
 * Mapper para convertir entre HistorialEstadoEnvio (entidad) y HistorialEstadoEnvioDTO.
 */
public class HistorialEstadoEnvioMapper {

    /**
     * Convierte de una entidad HistorialEstadoEnvio a DTO
     */
    public static HistorialEstadoEnvioDTO toDto(HistorialEstadoEnvio historialEstadoEnvio){
        HistorialEstadoEnvioDTO historialEstadoEnvioDTO = new HistorialEstadoEnvioDTO();
        historialEstadoEnvioDTO.setId(historialEstadoEnvio.getId());
        historialEstadoEnvioDTO.setEnvio(EnvioMapper.toDto(historialEstadoEnvio.getEnvio()));

        if(historialEstadoEnvio.getEstadoAnterior() != null)
            historialEstadoEnvioDTO.setEstadoAnterior(historialEstadoEnvio.getEstadoAnterior());

        historialEstadoEnvioDTO.setEstadoNuevo(historialEstadoEnvio.getEstadoNuevo());
        historialEstadoEnvioDTO.setFecha(historialEstadoEnvio.getFecha().toString());

        // Incluir observación si existe
        if(historialEstadoEnvio.getObservacion() != null)
            historialEstadoEnvioDTO.setObservacion(historialEstadoEnvio.getObservacion());

        return historialEstadoEnvioDTO;
    }

    /**
     * Convierte de DTO a entidad HistorialEstadoEnvio
     */
    public static HistorialEstadoEnvio toEntity(HistorialEstadoEnvioDTO historialEstadoEnvioDTO){
        HistorialEstadoEnvio historialEstadoEnvio = new HistorialEstadoEnvio();
        historialEstadoEnvio.setId(historialEstadoEnvioDTO.getId());
        historialEstadoEnvio.setEnvio(EnvioMapper.toEntity(historialEstadoEnvioDTO.getEnvio()));

        if(historialEstadoEnvioDTO.getEstadoAnterior() != null)
            historialEstadoEnvio.setEstadoAnterior(historialEstadoEnvioDTO.getEstadoAnterior());

        historialEstadoEnvio.setEstadoNuevo(historialEstadoEnvioDTO.getEstadoNuevo());

        if (historialEstadoEnvioDTO.getFecha() != null) {
            historialEstadoEnvio.setFecha(LocalDateTime.parse(historialEstadoEnvioDTO.getFecha()));
        } else {
            historialEstadoEnvio.setFecha(LocalDateTime.now());
        }

        // Incluir observación si existe
        if(historialEstadoEnvioDTO.getObservacion() != null)
            historialEstadoEnvio.setObservacion(historialEstadoEnvioDTO.getObservacion());

        return historialEstadoEnvio;
    }
}