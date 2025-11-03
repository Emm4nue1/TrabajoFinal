package com.example.demo.service;

import com.example.demo.dto.HistorialEstadoEnvioDTO;
import com.example.demo.mapper.HistorialEstadoEnvioMapper;
import com.example.demo.model.Envio;
import com.example.demo.model.HistorialEstadoEnvio;
import com.example.demo.model.enviostate.EnvioEstado;
import com.example.demo.repository.EnvioRepository;
import com.example.demo.repository.HistorialEstadoEnvioRepository;
import com.example.demo.util.Utils;
import jakarta.persistence.Entity;
import jakarta.transaction.Transactional;
import org.hibernate.query.NativeQuery;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class HistorialEstadoEnvioService {
    private final HistorialEstadoEnvioRepository historialEstadoEnvioRepository;
    private final EnvioRepository envioRepository;

    public HistorialEstadoEnvioService(HistorialEstadoEnvioRepository historialEstadoEnvioRepository, EnvioRepository envioRepository) {
        this.historialEstadoEnvioRepository = historialEstadoEnvioRepository;
        this.envioRepository = envioRepository;
    }

    @Transactional
    public HistorialEstadoEnvioDTO crearHistorialEstadoEnvio(HistorialEstadoEnvioDTO historialEstadoEnvioDTO) {

        validacionCrearHistorialEstadoEnvio(historialEstadoEnvioDTO);

        if(historialEstadoEnvioDTO.getFecha()==null)
            historialEstadoEnvioDTO.setFecha(LocalDateTime.now().toString());

        HistorialEstadoEnvio historialEstadoEnvio = HistorialEstadoEnvioMapper.toEntity(historialEstadoEnvioDTO);

        Envio envioPersistido = envioRepository.findById(historialEstadoEnvioDTO.getEnvio().getId()).orElseThrow(() -> new IllegalArgumentException("Envio no encontrado"));
        historialEstadoEnvio.setEnvio(envioPersistido);

        historialEstadoEnvio=historialEstadoEnvioRepository.save(historialEstadoEnvio);
        return  HistorialEstadoEnvioMapper.toDto(historialEstadoEnvio);
    }

    private  void validacionCrearHistorialEstadoEnvio(HistorialEstadoEnvioDTO historialEstadoEnvioDTO){
        if(historialEstadoEnvioDTO.getEnvio() == null)
            throw new IllegalArgumentException("El envío asociado al historial no puede ser nulo");
    }

    public void limpiar(){
        historialEstadoEnvioRepository.deleteAll();
    }

}
