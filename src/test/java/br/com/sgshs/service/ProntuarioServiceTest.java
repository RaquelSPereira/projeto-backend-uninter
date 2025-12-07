package br.com.sgshs.service;

import br.com.sgshs.dtos.ProntuarioDTO;
import br.com.sgshs.entity.Consulta;
import br.com.sgshs.entity.Prontuario;
import br.com.sgshs.repository.ConsultaRepository;
import br.com.sgshs.repository.ProntuarioRepository;
import br.com.sgshs.utils.MergeUtils;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProntuarioServiceTest {

    @Mock
    private ProntuarioRepository prontuarioRepository;

    @Mock
    private ConsultaRepository consultaRepository;

    @InjectMocks
    private ProntuarioService prontuarioService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void deveCriarProntuario() {
        ProntuarioDTO dto = new ProntuarioDTO();
        dto.setConsultaId(1L);
        dto.setDescricao("Paciente com dores de cabeça");
        dto.setDataRegistro(LocalDate.now().atStartOfDay());

        Consulta consulta = new Consulta();
        consulta.setId(1L);

        when(consultaRepository.findById(1L)).thenReturn(Optional.of(consulta));

        Prontuario prontuarioSalvo = new Prontuario();
        prontuarioSalvo.setId(10L);
        prontuarioSalvo.setConsulta(consulta);
        prontuarioSalvo.setDescricao(dto.getDescricao());
        prontuarioSalvo.setDataRegistro(dto.getDataRegistro());

        when(prontuarioRepository.save(any(Prontuario.class))).thenReturn(prontuarioSalvo);

        Prontuario resultado = prontuarioService.criar(dto);

        assertNotNull(resultado);
        assertEquals(10L, resultado.getId());
        assertEquals("Paciente com dores de cabeça", resultado.getDescricao());
        verify(consultaRepository).findById(1L);
        verify(prontuarioRepository).save(any(Prontuario.class));
    }

    @Test
    void deveBuscarPorId() {
        Prontuario prontuario = new Prontuario();
        prontuario.setId(5L);

        when(prontuarioRepository.findById(5L)).thenReturn(Optional.of(prontuario));

        Prontuario resultado = prontuarioService.buscarPorId(5L);

        assertNotNull(resultado);
        assertEquals(5L, resultado.getId());
        verify(prontuarioRepository).findById(5L);
    }

    @Test
    void deveLancarErroAoBuscarPorIdInexistente() {
        when(prontuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> prontuarioService.buscarPorId(99L));
    }

    @Test
    void deveListarTodos() {
        Prontuario p1 = new Prontuario();
        p1.setId(1L);

        Prontuario p2 = new Prontuario();
        p2.setId(2L);

        when(prontuarioRepository.findAll()).thenReturn(List.of(p1, p2));

        List<Prontuario> lista = prontuarioService.listar();

        assertEquals(2, lista.size());
        verify(prontuarioRepository).findAll();
    }

    @Test
    void deveAtualizarProntuario() {
        Prontuario existente = new Prontuario();
        existente.setId(1L);
        existente.setDescricao("Descrição antiga");

        ProntuarioDTO novosDados = new ProntuarioDTO();
        novosDados.setDescricao("Nova descrição atualizada");

        when(prontuarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(prontuarioRepository.save(existente)).thenReturn(existente);

        // mock do MergeUtils
        Mockito.mockStatic(MergeUtils.class);

        Prontuario resultado = prontuarioService.atualizar(1L, novosDados);

        assertNotNull(resultado);
        verify(prontuarioRepository).findById(1L);
        verify(prontuarioRepository).save(existente);
    }
}
