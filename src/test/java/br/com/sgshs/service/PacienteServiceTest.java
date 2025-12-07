package br.com.sgshs.service;

import br.com.sgshs.dtos.PacienteDTO;
import br.com.sgshs.entity.Paciente;
import br.com.sgshs.entity.Usuario;
import br.com.sgshs.repository.PacienteRepository;
import br.com.sgshs.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PacienteServiceTest {

    private PacienteRepository pacienteRepository;
    private UsuarioRepository usuarioRepository;
    private PacienteService pacienteService;


    @BeforeEach
    void setup() {
        pacienteRepository = mock(PacienteRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        pacienteService = new PacienteService(pacienteRepository, usuarioRepository);
        MockitoAnnotations.openMocks(this);
    }


    @Test
    void deveCriarPacienteComSucesso() {
        PacienteDTO dto = new PacienteDTO();
        dto.setCpf("12345678909");
        dto.setNome("Maria");
        dto.setUsuarioUsername("maria.user");
        dto.setDataNascimento(LocalDate.of(1990, 1, 1));
        dto.setEndereco("Rua X");
        dto.setTelefone("9999");

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("maria.user");

        when(usuarioRepository.findByUsername("maria.user"))
                .thenReturn(Optional.of(usuario));

        when(pacienteRepository.findByCpf("12345678909"))
                .thenReturn(Optional.empty());

        Paciente salvo = Paciente.builder()
                .id(1L)
                .cpf("12345678909")
                .nome("Maria")
                .usuario(usuario)
                .build();

        when(pacienteRepository.save(ArgumentMatchers.any(Paciente.class)))
                .thenReturn(salvo);

        Paciente resultado = pacienteService.criar(dto);

        assertNotNull(resultado);
        assertEquals("12345678909", resultado.getCpf());
        assertEquals("Maria", resultado.getNome());
        assertEquals(usuario, resultado.getUsuario());
    }

    @Test
    void deveFalharAoCriarUsuarioNaoExistente() {
        PacienteDTO dto = new PacienteDTO();
        dto.setCpf("12345678909");
        dto.setUsuarioUsername("inexistente");

        when(usuarioRepository.findByUsername("inexistente"))
                .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> pacienteService.criar(dto));
    }

    @Test
    void deveFalharQuandoCpfJaExiste() {
        PacienteDTO dto = new PacienteDTO();
        dto.setCpf("12345678909");
        dto.setUsuarioUsername("user");

        Usuario usuario = new Usuario();
        usuario.setUsername("user");

        when(usuarioRepository.findByUsername("user"))
                .thenReturn(Optional.of(usuario));

        when(pacienteRepository.findByCpf("12345678909"))
                .thenReturn(Optional.of(new Paciente()));

        assertThrows(NoSuchElementException.class,
                () -> pacienteService.criar(dto));
    }

    @Test
    void deveBuscarPorIdComSucesso() {
        Paciente paciente = new Paciente();
        paciente.setId(10L);

        when(pacienteRepository.findById(10L))
                .thenReturn(Optional.of(paciente));

        Paciente resultado = pacienteService.buscarPorId(10L);

        assertEquals(10L, resultado.getId());
    }

    @Test
    void deveFalharBuscarPorIdInexistente() {
        when(pacienteRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> pacienteService.buscarPorId(10L));
    }

    @Test
    void deveBuscarPorCpfComSucesso() {
        Paciente p = new Paciente();
        p.setCpf("11122233344");

        when(pacienteRepository.findByCpf("11122233344"))
                .thenReturn(Optional.of(p));

        Paciente resultado = pacienteService.buscarPorCpf("11122233344");

        assertEquals("11122233344", resultado.getCpf());
    }

    @Test
    void deveFalharBuscarCpfInexistente() {
        when(pacienteRepository.findByCpf("111"))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> pacienteService.buscarPorCpf("111"));
    }

    @Test
    void deveListarPacientes() {
        List<Paciente> lista = Arrays.asList(new Paciente(), new Paciente());

        when(pacienteRepository.findAll()).thenReturn(lista);

        List<Paciente> resultado = pacienteService.listar();

        assertEquals(2, resultado.size());
    }

    @Test
    void deveAtualizarPaciente() {
        Paciente existente = new Paciente();
        existente.setId(1L);
        existente.setNome("Antigo");
        existente.setCpf("12312312399");

        when(pacienteRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        PacienteDTO dto = new PacienteDTO();
        dto.setNome("Novo Nome");
        dto.setUsuarioUsername("novoUser");

        Usuario usuario = new Usuario();
        usuario.setUsername("novoUser");

        when(usuarioRepository.findByUsername("novoUser"))
                .thenReturn(Optional.of(usuario));

        when(pacienteRepository.save(existente)).thenReturn(existente);

        Paciente resultado = pacienteService.atualizar(1L, dto);

        assertEquals("Novo Nome", resultado.getNome());
        assertEquals(usuario, resultado.getUsuario());
    }

    @Test
    void deveFalharAtualizarPacienteInexistente() {
        when(pacienteRepository.findById(5L))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> pacienteService.atualizar(5L, new PacienteDTO()));
    }
}
