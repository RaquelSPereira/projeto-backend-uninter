package br.com.sgshs.service;

import br.com.sgshs.dtos.ExameDTO;
import br.com.sgshs.entity.Exame;
import br.com.sgshs.entity.Paciente;
import br.com.sgshs.entity.ProfissionalSaude;
import br.com.sgshs.repository.ExameRepository;
import br.com.sgshs.utils.MergeUtils;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExameServiceTest {

    private ExameRepository exameRepository;
    private PacienteService pacienteService;
    private ProfissionalService profissionalService;
    private ExameService exameService;


    @BeforeEach
    void setup() {
        exameRepository = mock(ExameRepository.class);
        pacienteService = mock(PacienteService.class);
        profissionalService = mock(ProfissionalService.class);

        exameService = new ExameService(exameRepository, pacienteService, profissionalService);
        MockitoAnnotations.openMocks(this);
    }


    @Test
    void deveCriarExameComSucesso() {
        ExameDTO dto = new ExameDTO();
        dto.setExame("Hemograma");
        dto.setPacienteId(10L);
        dto.setProfissionalId(20L);
        dto.setData(LocalDate.of(2024, 1, 1));
        dto.setHora(LocalTime.of(10, 30));
        dto.setDataEmissao(LocalDate.now());

        Paciente paciente = new Paciente();
        paciente.setId(10L);

        ProfissionalSaude profissional = new ProfissionalSaude();
        profissional.setId(20L);

        Exame exameSalvo = Exame.builder()
                .id(1L)
                .exame("Hemograma")
                .paciente(paciente)
                .profissional(profissional)
                .build();

        when(pacienteService.buscarPorId(10L)).thenReturn(paciente);
        when(profissionalService.buscarPorId(20L)).thenReturn(profissional);
        when(exameRepository.save(any(Exame.class))).thenReturn(exameSalvo);

        Exame resultado = exameService.criar(dto);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Hemograma", resultado.getExame());
        assertEquals(paciente, resultado.getPaciente());
    }

    @Test
    void deveBuscarPorIdComSucesso() {
        Exame exame = new Exame();
        exame.setId(5L);

        when(exameRepository.findById(5L)).thenReturn(Optional.of(exame));

        Exame resultado = exameService.buscarPorId(5L);

        assertEquals(5L, resultado.getId());
    }

    @Test
    void deveFalharAoBuscarIdInexistente() {
        when(exameRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> exameService.buscarPorId(5L));
    }

    @Test
    void deveBuscarPorPacienteCpfComSucesso() {
        Paciente paciente = new Paciente();
        paciente.setId(1L);

        List<Exame> listaExames = Arrays.asList(new Exame(), new Exame());

        when(pacienteService.buscarPorCpf("123"))
                .thenReturn(paciente);

        when(exameRepository.findByPacienteId(1L))
                .thenReturn(Optional.of(listaExames));

        List<Exame> resultado = exameService.buscarPorPacienteCpf("123");

        assertEquals(2, resultado.size());
    }

    @Test
    void deveFalharQuandoPacienteNaoTemExames() {
        Paciente paciente = new Paciente();
        paciente.setId(1L);

        when(pacienteService.buscarPorCpf("123")).thenReturn(paciente);
        when(exameRepository.findByPacienteId(1L)).thenReturn(Optional.of(Collections.emptyList()));

        assertThrows(EntityNotFoundException.class,
                () -> exameService.buscarPorPacienteCpf("123"));
    }

    @Test
    void deveFalharQuandoPacienteNaoExiste() {
        when(pacienteService.buscarPorCpf("123"))
                .thenThrow(new EntityNotFoundException("Paciente não encontrado"));

        assertThrows(EntityNotFoundException.class,
                () -> exameService.buscarPorPacienteCpf("123"));
    }

    @Test
    void deveListarExames() {
        when(exameRepository.findAll())
                .thenReturn(Arrays.asList(new Exame(), new Exame(), new Exame()));

        List<Exame> resultado = exameService.listar();

        assertEquals(3, resultado.size());
    }

    @Test
    void deveAtualizarExame() {
        Exame existente = new Exame();
        existente.setId(1L);
        existente.setExame("Antigo");

        Exame novosDados = new Exame();
        novosDados.setExame("Novo");

        when(exameRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(exameRepository.save(existente)).thenReturn(existente);

        Exame resultado = exameService.atualizar(1L, novosDados);

        assertEquals("Novo", resultado.getExame());
    }

    @Test
    void deveFalharAoAtualizarExameInexistente() {
        when(exameRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> exameService.atualizar(1L, new Exame()));
    }

    // -----------------------------------------------------
    // Deletar
    // -----------------------------------------------------
    @Test
    void deveDeletarSucesso() {
        doNothing().when(exameRepository).deleteById(10L);

        exameService.deletar(10L);

        verify(exameRepository, times(1)).deleteById(10L);
    }
}
