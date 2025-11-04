package service;
import com.example.demo.DemoApplication;
import com.example.demo.dto.*;
import com.example.demo.service.*;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test Case completo para RutaService
 * Incluye validaciones de:
 * - Capacidad de peso y volumen
 * - Refrigeración
 * - NUEVO: Rango de temperatura compatible
 */
@SpringBootTest(classes = DemoApplication.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Transactional
public class RutaServiceTestCase {

    @Autowired
    private RutaService rutaService;

    @Autowired
    private VehiculoService vehiculoService;

    @Autowired
    private EnvioService envioService;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private PaqueteService paqueteService;

    VehiculoDTO vehiculoNoRefrigerado;
    VehiculoDTO vehiculoRefrigerado;
    VehiculoDTO vehiculoRefrigeradoIncompatible;
    VehiculoDTO vehiculoPequeno;

    ClienteDTO remitente;
    ClienteDTO destinatario;

    EnvioDTO envioConPaqueteFragil;
    EnvioDTO envioConPaqueteRefrigerado;
    EnvioDTO envioConPaqueteRefrigeradoIncompatible;

    @BeforeEach
    public void setUp() {
        // Crear clientes
        remitente = ClienteDTO.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .dni("12345678")
                .email("juan@example.com")
                .calle("Av. Principal")
                .numCasa(100L)
                .codPostal("4600")
                .build();
        remitente = clienteService.crearCliente(remitente);

        destinatario = ClienteDTO.builder()
                .nombre("María")
                .apellido("González")
                .dni("87654321")
                .email("maria@example.com")
                .calle("Calle Secundaria")
                .numCasa(200L)
                .codPostal("4600")
                .build();
        destinatario = clienteService.crearCliente(destinatario);

        // Vehículos
        vehiculoNoRefrigerado = VehiculoDTO.builder()
                .patente("NOREF" + System.currentTimeMillis())
                .capPeso(1000.0)
                .capVolumen(50.0)
                .refrigerado(false)
                .build();

        vehiculoRefrigerado = VehiculoDTO.builder()
                .patente("REFRI" + System.currentTimeMillis())
                .capPeso(1500.0)
                .capVolumen(80.0)
                .refrigerado(true)
                .rangTempMin(-5.0)  // Soporta de -5°C a 5°C
                .rangTempMax(5.0)
                .build();

        vehiculoRefrigeradoIncompatible = VehiculoDTO.builder()
                .patente("REFIN" + System.currentTimeMillis())
                .capPeso(1500.0)
                .capVolumen(80.0)
                .refrigerado(true)
                .rangTempMin(0.0)   // Soporta de 0°C a 10°C
                .rangTempMax(10.0)
                .build();

        vehiculoPequeno = VehiculoDTO.builder()
                .patente("PEQUE" + System.currentTimeMillis())
                .capPeso(100.0)
                .capVolumen(25.0)
                .refrigerado(false)
                .build();

        // Paquete frágil
        PaqueteDTO paqueteFragil = PaqueteDTO.builder()
                .codigo("PF" + System.currentTimeMillis())
                .peso(50.0)
                .volumen(20.0)
                .tipo("PF")
                .nivelFragilidad("BAJA")
                .seguroAdicional(true)
                .build();

        List<PaqueteDTO> paquetesFragiles = new ArrayList<>();
        paquetesFragiles.add(paqueteFragil);

        envioConPaqueteFragil = EnvioDTO.builder()
                .remitente(remitente)
                .destinatario(destinatario)
                .direccionEntrega("Av. Libertador 1234")
                .estadoEnvio("GENERADO")
                .comprobanteEntrega(false)
                .paquetes(paquetesFragiles)
                .codPostal("4600")
                .build();

        // Paquete refrigerado COMPATIBLE (temperatura objetivo: 2°C, rango -2 a 4°C)
        PaqueteDTO paqueteRefrigerado = PaqueteDTO.builder()
                .codigo("PR" + System.currentTimeMillis())
                .peso(100.0)
                .volumen(30.0)
                .tipo("PR")
                .temperaturaObjetivo(2.0)   // Objetivo: 2°C
                .rangoMinimo(-2.0)          // Rango: -2°C a 4°C
                .rangoMaximo(4.0)
                .maxHsFueraFrio(2)
                .build();

        List<PaqueteDTO> paquetesRefrigerados = new ArrayList<>();
        paquetesRefrigerados.add(paqueteRefrigerado);

        envioConPaqueteRefrigerado = EnvioDTO.builder()
                .remitente(remitente)
                .destinatario(destinatario)
                .direccionEntrega("Calle Belgrano 567")
                .estadoEnvio("GENERADO")
                .comprobanteEntrega(false)
                .paquetes(paquetesRefrigerados)
                .codPostal("4600")
                .build();

        // Paquete refrigerado INCOMPATIBLE (temperatura objetivo: -10°C)
        PaqueteDTO paqueteRefrigeradoIncompatible = PaqueteDTO.builder()
                .codigo("PRI" + System.currentTimeMillis())
                .peso(80.0)
                .volumen(25.0)
                .tipo("PR")
                .temperaturaObjetivo(-10.0)  // Objetivo: -10°C (muy frío para el vehículo)
                .rangoMinimo(-15.0)
                .rangoMaximo(-5.0)
                .maxHsFueraFrio(1)
                .build();

        List<PaqueteDTO> paquetesIncompatibles = new ArrayList<>();
        paquetesIncompatibles.add(paqueteRefrigeradoIncompatible);

        envioConPaqueteRefrigeradoIncompatible = EnvioDTO.builder()
                .remitente(remitente)
                .destinatario(destinatario)
                .direccionEntrega("Calle Fría 999")
                .estadoEnvio("GENERADO")
                .comprobanteEntrega(false)
                .paquetes(paquetesIncompatibles)
                .codPostal("4600")
                .build();
    }

    // ========== TESTS EXITOSOS ==========

    @Test
    public void testCrearRutaVacia_Exitoso() {
        VehiculoDTO vehiculoCreado = vehiculoService.crearVehiculo(vehiculoNoRefrigerado);

        RutaDTO rutaDTO = RutaDTO.builder()
                .fecha(LocalDate.now())
                .vehiculo(vehiculoCreado)
                .envios(new ArrayList<>())
                .build();
        RutaDTO resultado = rutaService.crearRuta(rutaDTO);

        assertNotNull(resultado);
        assertNotNull(resultado.getId());
        assertEquals(0, resultado.getCantidadEnvios());
    }

    @Test
    public void testAgregarEnvioFragil_Exitoso() {
        VehiculoDTO vehiculoCreado = vehiculoService.crearVehiculo(vehiculoNoRefrigerado);

        RutaDTO rutaDTO = RutaDTO.builder()
                .fecha(LocalDate.now())
                .vehiculo(vehiculoCreado)
                .envios(new ArrayList<>())
                .build();
        RutaDTO rutaCreada = rutaService.crearRuta(rutaDTO);

        EnvioDTO envioCreado = envioService.crearEnvio(envioConPaqueteFragil);
        RutaDTO rutaActualizada = rutaService.agregarEnvio(rutaCreada.getId(), envioCreado.getId());

        assertNotNull(rutaActualizada);
        assertEquals(1, rutaActualizada.getCantidadEnvios());
    }

    @Test
    public void testAgregarEnvioRefrigeradoCompatible_Exitoso() {
        VehiculoDTO vehiculoCreado = vehiculoService.crearVehiculo(vehiculoRefrigerado);

        RutaDTO rutaDTO = RutaDTO.builder()
                .fecha(LocalDate.now())
                .vehiculo(vehiculoCreado)
                .envios(new ArrayList<>())
                .build();
        RutaDTO rutaCreada = rutaService.crearRuta(rutaDTO);

        EnvioDTO envioCreado = envioService.crearEnvio(envioConPaqueteRefrigerado);

        // El vehículo soporta -5°C a 5°C
        // El paquete necesita 2°C (rango -2°C a 4°C)
        // ✅ DEBE FUNCIONAR
        assertDoesNotThrow(() -> {
            rutaService.agregarEnvio(rutaCreada.getId(), envioCreado.getId());
        });
    }

    // ========== TESTS DE VALIDACIÓN (DEBEN FALLAR) ==========

    @Test
    public void testAgregarEnvioRefrigeradoAVehiculoNoRefrigerado_Error() {
        VehiculoDTO vehiculo = vehiculoService.crearVehiculo(vehiculoNoRefrigerado);

        RutaDTO ruta = RutaDTO.builder()
                .fecha(LocalDate.now())
                .vehiculo(vehiculo)
                .envios(new ArrayList<>())
                .build();
        RutaDTO rutaCreada = rutaService.crearRuta(ruta);

        EnvioDTO envioRefrigerado = envioService.crearEnvio(envioConPaqueteRefrigerado);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> rutaService.agregarEnvio(rutaCreada.getId(), envioRefrigerado.getId())
        );

        assertTrue(exception.getMessage().contains("no es refrigerado"));
    }

    @Test
    public void testAgregarEnvioConTemperaturaIncompatible_Error() {
        VehiculoDTO vehiculo = vehiculoService.crearVehiculo(vehiculoRefrigerado);

        RutaDTO ruta = RutaDTO.builder()
                .fecha(LocalDate.now())
                .vehiculo(vehiculo)
                .envios(new ArrayList<>())
                .build();
        RutaDTO rutaCreada = rutaService.crearRuta(ruta);

        EnvioDTO envioIncompatible = envioService.crearEnvio(envioConPaqueteRefrigeradoIncompatible);

        // El vehículo soporta -5°C a 5°C
        // El paquete necesita -10°C
        // ❌ DEBE FALLAR
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> rutaService.agregarEnvio(rutaCreada.getId(), envioIncompatible.getId())
        );

        assertTrue(exception.getMessage().contains("rango de temperatura"));
    }

    @Test
    public void testExcederCapacidadPeso_Error() {
        VehiculoDTO vehiculo = vehiculoService.crearVehiculo(vehiculoPequeno);

        RutaDTO ruta = RutaDTO.builder()
                .fecha(LocalDate.now())
                .vehiculo(vehiculo)
                .envios(new ArrayList<>())
                .build();
        RutaDTO rutaCreada = rutaService.crearRuta(ruta);

        EnvioDTO envio1 = envioService.crearEnvio(envioConPaqueteFragil);
        rutaService.agregarEnvio(rutaCreada.getId(), envio1.getId());

        // Crear envío que exceda la capacidad
        PaqueteDTO paquetePesado = PaqueteDTO.builder()
                .codigo("PESADO" + System.currentTimeMillis())
                .peso(60.0)
                .volumen(10.0)
                .tipo("PF")
                .nivelFragilidad("BAJA")
                .seguroAdicional(false)
                .build();

        List<PaqueteDTO> paquetes = new ArrayList<>();
        paquetes.add(paquetePesado);

        EnvioDTO envio2 = EnvioDTO.builder()
                .remitente(remitente)
                .destinatario(destinatario)
                .direccionEntrega("Otra dirección")
                .estadoEnvio("GENERADO")
                .comprobanteEntrega(false)
                .paquetes(paquetes)
                .codPostal("4600")
                .build();

        EnvioDTO envio2Creado = envioService.crearEnvio(envio2);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> rutaService.agregarEnvio(rutaCreada.getId(), envio2Creado.getId())
        );

        assertTrue(exception.getMessage().contains("capacidad de peso"));
    }

    @Test
    public void testConsultarEnviosPorRutaYFecha() {
        VehiculoDTO vehiculo = vehiculoService.crearVehiculo(vehiculoNoRefrigerado);

        LocalDate fechaHoy = LocalDate.now();
        RutaDTO ruta = RutaDTO.builder()
                .fecha(fechaHoy)
                .vehiculo(vehiculo)
                .envios(new ArrayList<>())
                .build();
        RutaDTO rutaCreada = rutaService.crearRuta(ruta);

        EnvioDTO envio = envioService.crearEnvio(envioConPaqueteFragil);
        rutaService.agregarEnvio(rutaCreada.getId(), envio.getId());

        List<RutaDTO> rutasPorFecha = rutaService.listarPorFecha(fechaHoy);

        assertNotNull(rutasPorFecha);
        assertFalse(rutasPorFecha.isEmpty());
    }
}