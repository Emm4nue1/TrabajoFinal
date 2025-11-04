package com.example.demo.model;

import com.example.demo.model.enviostate.EnvioEstado;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.Date;
@Data
@Table(name="HistorialEstadoEnvios")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
public class HistorialEstadoEnvio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //@OneToOne
    //MUCHOS historiales → UN envío
    @ManyToOne
    @JoinColumn(name = "envio_id", nullable = false)
    private Envio envio;

    @Column(name="estado_anterior")
    private String estadoAnterior;

    @Column(name="estado_nuevo", nullable=false)
    private String estadoNuevo;

    @PastOrPresent
    @Column(nullable = false)
    private LocalDateTime fecha;

    //aumento de tamaño
    @Column(nullable = true, length = 255)
    private String observacion;
}
