package com.example.demo.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class HistorialEstadoEnvioDTO {
    private Long id;
    private EnvioDTO envio;
    private String estadoAnterior;
    private String estadoNuevo;
    private String fecha;

    //agregado
    private String observacion;
}
