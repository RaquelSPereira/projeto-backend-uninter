package br.com.sgshs.service;

import br.com.sgshs.dtos.ReceitaDTO;
import br.com.sgshs.entity.Paciente;
import br.com.sgshs.entity.ProfissionalSaude;
import br.com.sgshs.entity.Receita;
import br.com.sgshs.repository.PacienteRepository;
import br.com.sgshs.repository.ProfissionalRepository;
import br.com.sgshs.repository.ReceitaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReceitaServiceTest {

    @Mock
    private ReceitaRepository receitaRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private ProfissionalRepository profissionalRepository;

    @InjectMocks
    private ReceitaService receitaService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void deveCriarReceita() {
        ReceitaDTO dto = new ReceitaDTO();
        dto.setPacienteId(1L);
        dto.setProfissionalId(2L);
        dto.setDataEmissao(LocalDate.now());
        dto.setValidade(LocalDate.now().plusDays(10));
        dto.setMedicamentos("Dipirona");

        Paciente paciente = new Paciente();
        paciente.setId(1L);

        ProfissionalSaude profissional = new ProfissionalSaude();
        profissional.setId(2L);

        Receita receitaSalva = new Receita();
        receitaSalva.setId(100L);
        receitaSalva.setPaciente(paciente);
        receitaSalva.setProfissional(profissional);
        receitaSalva.setMedicamentos("Dipirona");

        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(profissional));
        when(receitaRepository.save(any(Receita.class))).thenReturn(receitaSalva);

        Receita resultado = receitaService.criar(dto);

        assertNotNull(resultado);
        assertEquals(100L, resultado.getId());
        assertEquals("Dipirona", resultado.getMedicamentos());
        verify(receitaRepository).save(any(Receita.class));
    }

    @Test
    void deveBuscarPorId() {
        Receita receita = new Receita();
        receita.setId(55L);

        when(receitaRepository.findById(55L)).thenReturn(Optional.of(receita));

        Receita resultado = receitaService.buscarPorId(55L);

        assertNotNull(resultado);
        assertEquals(55L, resultado.getId());
        verify(receitaRepository).findById(55L);
    }

    @Test
    void deveListarTodas() {
        Receita r1 = new Receita();
        r1.setId(1L);

        Receita r2 = new Receita();
        r2.setId(2L);

        when(receitaRepository.findAll()).thenReturn(List.of(r1, r2));

        List<Receita> lista = receitaService.listar();

        assertEquals(2, lista.size());
        verify(receitaRepository).findAll();
    }

    @Test
    void deveAtualizarReceita() {
        Receita existente = new Receita();
        existente.setId(1L);
        existente.setMedicamentos("Antigo");

        ReceitaDTO novos = new ReceitaDTO();
        novos.setPacienteId(10L);
        novos.setProfissionalId(20L);
        novos.setMedicamentos("Novo");
        novos.setDataEmissao(LocalDate.now());
        novos.setValidade(LocalDate.now().plusDays(5));

        Paciente paciente = new Paciente();
        paciente.setId(10L);

        ProfissionalSaude profissional = new ProfissionalSaude();
        profissional.setId(20L);

        when(receitaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(pacienteRepository.findById(10L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(20L)).thenReturn(Optional.of(profissional));
        when(receitaRepository.save(existente)).thenReturn(existente);

        Receita resultado = receitaService.atualizar(1L, novos);

        assertNotNull(resultado);
        assertEquals("Novo", resultado.getMedicamentos());
        assertEquals(10L, resultado.getPaciente().getId());
        assertEquals(20L, resultado.getProfissional().getId());

        verify(receitaRepository).findById(1L);
        verify(receitaRepository).save(existente);
    }

    @Test
    void deveLancarErroAoAtualizarIdInexistente() {
        ReceitaDTO dto = new ReceitaDTO();
        dto.setPacienteId(1L);
        dto.setProfissionalId(2L);

        when(receitaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> receitaService.atualizar(99L, dto));
    }
}
