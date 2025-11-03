package service;
import com.example.demo.DemoApplication;
import com.example.demo.dto.ClienteDTO;
import com.example.demo.service.ClienteService;
import com.example.demo.service.EnvioService;
import com.example.demo.service.HistorialEstadoEnvioService;
import com.example.demo.service.PaqueteService;
import com.example.demo.dto.EnvioDTO;
import com.example.demo.dto.PaqueteDTO;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(classes = DemoApplication.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Transactional
@Slf4j
public class EnvioServiceTestCase {

    @Autowired
    private EnvioService envioService;
    @Autowired
    private HistorialEstadoEnvioService historialEstadoEnvioService;
    @Autowired
    private ClienteService clienteService;
    @Autowired
    private PaqueteService paqueteService;

    PaqueteDTO paqueteDTO1, paqueteDTO2;
    EnvioDTO envioDto, envioDto2;
    ClienteDTO clienteDTO1, clienteDTO2;
    List<PaqueteDTO> paquetes;

    @BeforeEach
    public void setUp() {
        historialEstadoEnvioService.limpiar();
        envioService.limpiar();
        //solamente cargamos los paquetes
        paqueteDTO1= PaqueteDTO.builder().codigo("H123").peso(50).volumen(30).
                nivelFragilidad("BAJA").seguroAdicional(true).tipo("PF").build();
        paqueteDTO2= PaqueteDTO.builder().codigo("GG123").peso(50).volumen(30).
                nivelFragilidad("ALTA").seguroAdicional(false).tipo("PF").build();
        paquetes=new ArrayList<>();
        paquetes.add(paqueteDTO1);
        clienteDTO1 = ClienteDTO.builder()
                .nombre("Juan")
                .apellido("Perez")
                .dni("45492312")
                .email("persona1@gmail.com")
                .calle("Calle Falsa")
                .numCasa(123L)
                .codPostal("4116")
                .build();

        clienteDTO2 = ClienteDTO.builder()
                .nombre("Maria")
                .apellido("Gomez")
                .dni("46523942")
                .email("persona2@gmail.com")
                .calle("Av. Siempre Viva")
                .numCasa(456L)
                .codPostal("9431")
                .build();
        envioService.limpiar();
        clienteService.limpiar();
        //cargamos a los clientes
        clienteDTO1 = clienteService.crearCliente(clienteDTO1);
        clienteDTO2 =clienteService.crearCliente(clienteDTO2);
    }
    @Transactional
    @Test
    public void testCrearEnvio(){
        envioDto = EnvioDTO.builder().
                remitente(clienteDTO1).
                destinatario(clienteDTO2).
                direccionEntrega("Rio Blanco").
                comprobanteEntrega(true).
                paquetes(paquetes).
                codPostal("codPostal").
                build();
        assertNotNull(envioService.crearEnvio(envioDto));
    }
    @Transactional
    @Test
    public void testListarEnvios(){
        envioDto = EnvioDTO.builder().
                remitente(clienteDTO1).
                destinatario(clienteDTO2).
                direccionEntrega("Rio Blanco").
                comprobanteEntrega(true).
                paquetes(paquetes).
                codPostal("codPostal").
                build();
        assertNotNull(envioService.crearEnvio(envioDto));
        List<PaqueteDTO> listaAux = new ArrayList<>();
        listaAux.add(paqueteDTO2);
        envioDto2 = EnvioDTO.builder().
                remitente(clienteDTO2).
                destinatario(clienteDTO1).
                direccionEntrega("Palpala").
                comprobanteEntrega(true).
                paquetes(listaAux).
                codPostal("codPostal2").
                build();
        assertNotNull(envioService.crearEnvio(envioDto2));
        assertEquals(2,envioService.listarEnvio().size());
    }
    @Transactional
    @Test
    public void testListarEnviosPorRemitente(){
        envioDto = EnvioDTO.builder().
                remitente(clienteDTO1).
                destinatario(clienteDTO2).
                direccionEntrega("Rio Blanco").
                comprobanteEntrega(true).
                paquetes(paquetes).
                codPostal("codPostal").
                build();
        assertNotNull(envioService.crearEnvio(envioDto));

        //creamos un nuevo cliente
        ClienteDTO clienteDTO3 = ClienteDTO.builder()
                .nombre("Esteban")
                .apellido("Tactaca")
                .dni("42931231")
                .email("persona3@gmail.com")
                .calle("Av. Libertad")
                .numCasa(231L)
                .codPostal("codPostal3")
                .build();
        clienteDTO3=clienteService.crearCliente(clienteDTO3);
        List<PaqueteDTO> listaAux = new ArrayList<>();
        listaAux.add(paqueteDTO2);

        envioDto2 = EnvioDTO.builder().
                remitente(clienteDTO1).
                destinatario(clienteDTO3).
                direccionEntrega("Palpala").
                comprobanteEntrega(true).
                paquetes(listaAux).
                codPostal("codPostal2").
                build();
        assertNotNull(envioService.crearEnvio(envioDto2));
        assertEquals(2,envioService.listarPorRemitente(clienteDTO1).size());
    }
    @Test
    public void testListarEnviosPorDestinatario(){
        envioDto = EnvioDTO.builder().
                remitente(clienteDTO1).
                destinatario(clienteDTO2).
                direccionEntrega("Rio Blanco").
                comprobanteEntrega(true).
                paquetes(paquetes).
                codPostal("codPostal").
                build();
        assertNotNull(envioService.crearEnvio(envioDto));

        //creamos un nuevo cliente
        ClienteDTO clienteDTO3 = ClienteDTO.builder()
                .nombre("Esteban")
                .apellido("Tactaca")
                .dni("42931231")
                .email("persona3@gmail.com")
                .calle("Av. Libertad")
                .numCasa(231L)
                .codPostal("codPostal3")
                .build();
        clienteDTO3=clienteService.crearCliente(clienteDTO3);
        List<PaqueteDTO> listaAux = new ArrayList<>();
        listaAux.add(paqueteDTO2);

        envioDto2 = EnvioDTO.builder().
                remitente(clienteDTO3).
                destinatario(clienteDTO2).
                direccionEntrega("Palpala").
                comprobanteEntrega(true).
                paquetes(listaAux).
                codPostal("codPostal2").
                build();
        assertNotNull(envioService.crearEnvio(envioDto2));
        assertEquals(2,envioService.listarPorDestinatario(clienteDTO2).size());
    }
    @Test
    public void testListarEnviosPorEstado(){
        envioDto = EnvioDTO.builder().
                remitente(clienteDTO1).
                destinatario(clienteDTO2).
                direccionEntrega("Rio Blanco").
                comprobanteEntrega(true).
                paquetes(paquetes).
                codPostal("codPostal").
                build();
        assertNotNull(envioService.crearEnvio(envioDto));
        List<PaqueteDTO> listaAux = new ArrayList<>();
        listaAux.add(paqueteDTO2);
        envioDto2 = EnvioDTO.builder().
                remitente(clienteDTO2).
                destinatario(clienteDTO1).
                direccionEntrega("Palpala").
                comprobanteEntrega(true).
                paquetes(listaAux).
                codPostal("codPostal2").
                build();
        assertNotNull(envioService.crearEnvio(envioDto2));
        assertEquals(2,envioService.listarPorEstado("Generado").size());
    }
}
