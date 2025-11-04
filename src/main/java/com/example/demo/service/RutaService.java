package com.example.demo.service;
import com.example.demo.dto.EnvioDTO;
import com.example.demo.dto.HistorialEstadoEnvioDTO;
import com.example.demo.dto.RutaDTO;
import com.example.demo.mapper.EnvioMapper;
import com.example.demo.model.enviostate.EnAlmacen;
import com.example.demo.model.enviostate.EnRuta;
import com.example.demo.repository.HistorialEstadoEnvioRepository;
import jakarta.transaction.Transactional;
import com.example.demo.mapper.RutaMapper;
import com.example.demo.model.Envio;
import com.example.demo.model.Ruta;
import com.example.demo.model.Vehiculo;
import com.example.demo.model.Paquete;
import com.example.demo.model.PaqueteRefrigerado;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.example.demo.repository.EnvioRepository;
import com.example.demo.repository.RutaRepository;
import com.example.demo.repository.VehiculoRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class RutaService {

    private final RutaRepository rutaRepository;
    private final VehiculoRepository vehiculoRepository;
    private final EnvioRepository envioRepository;
    private final HistorialEstadoEnvioRepository historialEstadoEnvioRepository;
    private final HistorialEstadoEnvioService historialEstadoEnvioService;

    public RutaService(RutaRepository rutaRepository, VehiculoRepository vehiculoRepository, EnvioRepository envioRepository, HistorialEstadoEnvioRepository historialEstadoEnvioRepository, HistorialEstadoEnvioService historialEstadoEnvioService) {
        this.rutaRepository = rutaRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.envioRepository = envioRepository;
        this.historialEstadoEnvioRepository = historialEstadoEnvioRepository;
        this.historialEstadoEnvioService = historialEstadoEnvioService;
    }

    @Transactional
    public RutaDTO crearRuta(RutaDTO rutaDTO) {
        Vehiculo vehiculo = vehiculoRepository.findById(rutaDTO.getVehiculo().getId())
                .orElseThrow(() -> new IllegalArgumentException("Vehículo no encontrado"));
        rutaRepository.findByVehiculoAndFecha(vehiculo, rutaDTO.getFecha()).ifPresent(r -> {
            throw new IllegalStateException("El vehículo ya tiene una ruta asignada para la fecha: " + rutaDTO.getFecha());
        });
        cambioEstadoEnvioEnAlmacen(rutaDTO);
        // Crear la ruta
        Ruta ruta = new Ruta();
        ruta.setFecha(rutaDTO.getFecha());
        ruta.setVehiculo(vehiculo);
        ruta.setEnvios(new ArrayList<>());

        ruta = rutaRepository.save(ruta);
        log.info("Ruta creada con ID: {} para el vehículo: {} en fecha: {}", ruta.getId(), vehiculo.getPatente(), ruta.getFecha());
        return RutaMapper.toDTO(ruta);
    }

    @Transactional
    public void cambioEstadoEnvioEnAlmacen(RutaDTO rutaDTO) {
        for (EnvioDTO envioDTO : rutaDTO.getEnvios()) {
            Envio envio = envioRepository.findById(envioDTO.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Envío no encontrado"));

            String estadoAnterior = envio.getEstadoEnvio().getNombreEstado();
            envio.cambiarEstado(new EnAlmacen());
            envioRepository.save(envio);

            HistorialEstadoEnvioDTO historial = new HistorialEstadoEnvioDTO();
            historial.setEnvio(EnvioMapper.toDto(envio));
            historial.setEstadoAnterior(estadoAnterior);
            historial.setEstadoNuevo(envio.getEstadoEnvio().getNombreEstado());

            historialEstadoEnvioService.crearHistorialEstadoEnvio(historial);
            log.info("Envío {} cambió de estado {} a EN_ALMACEN", envio.getId(), estadoAnterior);
        }
    }

    @Transactional
    public void cambioEstadoEnvioEnRuta(RutaDTO rutaDTO) {
        for (EnvioDTO envioDTO : rutaDTO.getEnvios()) {
            Envio envio = envioRepository.findById(envioDTO.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Envío no encontrado"));

            String estadoAnterior = envio.getEstadoEnvio().getNombreEstado();
            envio.cambiarEstado(new EnRuta());
            envioRepository.save(envio);

            HistorialEstadoEnvioDTO historial = new HistorialEstadoEnvioDTO();
            historial.setEnvio(EnvioMapper.toDto(envio));
            historial.setEstadoAnterior(estadoAnterior);
            historial.setEstadoNuevo(envio.getEstadoEnvio().getNombreEstado());

            historialEstadoEnvioService.crearHistorialEstadoEnvio(historial);
            log.info("Envío {} cambió de estado {} a EN_RUTA", envio.getId(), estadoAnterior);
        }
    }

    @Transactional
    public RutaDTO agregarEnvio(Long rutaId, Long envioId) {
        Ruta ruta = rutaRepository.findById(rutaId)
                .orElseThrow(() -> new IllegalArgumentException("Ruta no encontrada"));

        Envio envio = envioRepository.findById(envioId)
                .orElseThrow(() -> new IllegalArgumentException("Envío no encontrado"));

        if (ruta.getEnvios().contains(envio)) {
            throw new IllegalStateException("El envío ya está asignado a esta ruta");
        }

        double pesoEnvio = 0.0;
        double volumenEnvio = 0.0;
        boolean tieneRefrigerados = false;

        for (Paquete paquete : envio.getPaquetes()) {
            pesoEnvio += paquete.getPeso();
            volumenEnvio += paquete.getVolumen();
            if (paquete instanceof PaqueteRefrigerado) {
                tieneRefrigerados = true;
            }
        }

        // Validación: el vehículo debe ser refrigerado si hay paquetes refrigerados
        if (tieneRefrigerados && !ruta.getVehiculo().getRefrigerado()) {
            log.error("Intento de agregar paquete refrigerado a vehículo no refrigerado. Ruta: {}, Envío: {}", rutaId, envioId);
            throw new IllegalStateException("El vehículo no es refrigerado pero el envío contiene paquetes refrigerados");
        }

        // NUEVA VALIDACIÓN: Rango de temperatura para paquetes refrigerados
        if (tieneRefrigerados) {
            validarRangoTemperatura(envio, ruta.getVehiculo());
        }

        double pesoActual = calcularPesoTotal(ruta);
        double volumenActual = calcularVolumenTotal(ruta);

        if (pesoActual + pesoEnvio > ruta.getVehiculo().getCapPeso()) {
            log.error("Capacidad de peso excedida. Ruta: {}, Peso actual: {}, Peso envío: {}, Capacidad: {}",
                    rutaId, pesoActual, pesoEnvio, ruta.getVehiculo().getCapPeso());
            throw new IllegalStateException("No hay suficiente capacidad de peso. Disponible: " +
                    (ruta.getVehiculo().getCapPeso() - pesoActual) + " kg, Requerido: " + pesoEnvio + " kg");
        }

        if (volumenActual + volumenEnvio > ruta.getVehiculo().getCapVolumen()) {
            log.error("Capacidad de volumen excedida. Ruta: {}, Volumen actual: {}, Volumen envío: {}, Capacidad: {}",
                    rutaId, volumenActual, volumenEnvio, ruta.getVehiculo().getCapVolumen());
            throw new IllegalStateException("No hay suficiente capacidad de volumen. Disponible: " +
                    (ruta.getVehiculo().getCapVolumen() - volumenActual) + " dm³, Requerido: " + volumenEnvio + " dm³");
        }

        ruta.getEnvios().add(envio);
        ruta = rutaRepository.save(ruta);
        log.info("Envío {} agregado exitosamente a la ruta {}. Peso total: {}/{} kg, Volumen total: {}/{} dm³",
                envioId, rutaId, pesoActual + pesoEnvio, ruta.getVehiculo().getCapPeso(),
                volumenActual + volumenEnvio, ruta.getVehiculo().getCapVolumen());

        return RutaMapper.toDTO(ruta);
    }

    /**
     * NUEVA FUNCIONALIDAD: Valida que el rango de temperatura del vehículo sea compatible
     * con la temperatura objetivo de los paquetes refrigerados
     */
    private void validarRangoTemperatura(Envio envio, Vehiculo vehiculo) {
        for (Paquete paquete : envio.getPaquetes()) {
            if (paquete instanceof PaqueteRefrigerado) {
                PaqueteRefrigerado paqueteRef = (PaqueteRefrigerado) paquete;
                Double tempObjetivo = paqueteRef.getTemperaturaObjetivo();
                Double rangoMin = paqueteRef.getRangoMinimo();
                Double rangoMax = paqueteRef.getRangoMaximo();

                // Verificar que la temperatura objetivo del paquete esté dentro del rango del vehículo
                if (vehiculo.getRangTempMin() == null || vehiculo.getRangTempMax() == null) {
                    log.error("Vehículo refrigerado {} no tiene rangos de temperatura configurados", vehiculo.getPatente());
                    throw new IllegalStateException("El vehículo refrigerado no tiene rangos de temperatura configurados");
                }

                // El vehículo debe poder mantener la temperatura objetivo del paquete
                if (tempObjetivo < vehiculo.getRangTempMin() || tempObjetivo > vehiculo.getRangTempMax()) {
                    log.error("Incompatibilidad de temperatura. Paquete {} requiere {}°C, vehículo {} soporta {}°C a {}°C",
                            paquete.getCodigo(), tempObjetivo, vehiculo.getPatente(), vehiculo.getRangTempMin(), vehiculo.getRangTempMax());
                    throw new IllegalStateException(
                            String.format("El rango de temperatura del vehículo (%s°C a %s°C) no es compatible con la temperatura objetivo del paquete %s (%s°C)",
                                    vehiculo.getRangTempMin(), vehiculo.getRangTempMax(), paquete.getCodigo(), tempObjetivo)
                    );
                }

                // Verificar que el rango del paquete esté contenido en el rango del vehículo
                if (rangoMin < vehiculo.getRangTempMin() || rangoMax > vehiculo.getRangTempMax()) {
                    log.error("Rango de temperatura incompatible. Paquete {} requiere {}°C a {}°C, vehículo {} soporta {}°C a {}°C",
                            paquete.getCodigo(), rangoMin, rangoMax, vehiculo.getPatente(), vehiculo.getRangTempMin(), vehiculo.getRangTempMax());
                    throw new IllegalStateException(
                            String.format("El rango de temperatura del paquete %s (%s°C a %s°C) excede el rango del vehículo (%s°C a %s°C)",
                                    paquete.getCodigo(), rangoMin, rangoMax, vehiculo.getRangTempMin(), vehiculo.getRangTempMax())
                    );
                }

                log.debug("Validación de temperatura exitosa para paquete {}. Temp objetivo: {}°C, Rango vehículo: {}°C a {}°C",
                        paquete.getCodigo(), tempObjetivo, vehiculo.getRangTempMin(), vehiculo.getRangTempMax());
            }
        }
    }

    @Transactional
    public List<RutaDTO> listarRutas() {
        List<Ruta> rutas = rutaRepository.findAll();
        log.info("Listando {} rutas", rutas.size());
        return RutaMapper.toDTOList(rutas);
    }

    @Transactional
    public RutaDTO buscarPorId(Long id) {
        Ruta ruta = rutaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ruta no encontrada con ID: " + id));
        return RutaMapper.toDTO(ruta);
    }

    @Transactional
    public List<RutaDTO> listarPorFecha(LocalDate fecha) {
        List<Ruta> rutas = rutaRepository.findByFecha(fecha);
        log.info("Encontradas {} rutas para la fecha {}", rutas.size(), fecha);
        return RutaMapper.toDTOList(rutas);
    }

    @Transactional
    public List<RutaDTO> listarPorRangoFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        List<Ruta> rutas = rutaRepository.findByFechaBetween(fechaInicio, fechaFin);
        log.info("Encontradas {} rutas entre {} y {}", rutas.size(), fechaInicio, fechaFin);
        return RutaMapper.toDTOList(rutas);
    }

    @Transactional
    public List<RutaDTO> listarRutasConEnvios() {
        List<Ruta> rutas = rutaRepository.findRutasConEnvios();
        log.info("Encontradas {} rutas con envíos", rutas.size());
        return RutaMapper.toDTOList(rutas);
    }

    private double calcularPesoTotal(Ruta ruta) {
        double total = 0.0;
        for (Envio envio : ruta.getEnvios()) {
            for (Paquete paquete : envio.getPaquetes()) {
                total += paquete.getPeso();
            }
        }
        return total;
    }

    private double calcularVolumenTotal(Ruta ruta) {
        double total = 0.0;
        for (Envio envio : ruta.getEnvios()) {
            for (Paquete paquete : envio.getPaquetes()) {
                total += paquete.getVolumen();
            }
        }
        return total;
    }
}