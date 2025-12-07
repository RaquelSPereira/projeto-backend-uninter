package br.com.sgshs.service;

import br.com.sgshs.dtos.AtivacaoProfissionalSaudeDTO;
import br.com.sgshs.dtos.ProfissionalSaudeDTO;
import br.com.sgshs.entity.ProfissionalSaude;
import br.com.sgshs.entity.Usuario;
import br.com.sgshs.enums.AreaProfissionalSaudeEnum;
import br.com.sgshs.repository.ProfissionalRepository;
import br.com.sgshs.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProfissionalServiceTest {

    private ProfissionalRepository profissionalRepository;
    private UsuarioRepository usuarioRepository;
    private ProfissionalService profissionalService;

    @BeforeEach
    void setup() {
        profissionalRepository = mock(ProfissionalRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        profissionalService = new ProfissionalService(profissionalRepository, usuarioRepository);
    }


    @Test
    void deveCriarProfissionalComSucesso() {
        ProfissionalSaudeDTO dto = new ProfissionalSaudeDTO();
        dto.setDocumento("123");
        dto.setNome("Ana");
        dto.setUsuarioUsername("ana.user");
        dto.setArea(AreaProfissionalSaudeEnum.ENFERMAGEM);
        dto.setEspecialidade("UTI");

        Usuario usuario = new Usuario();
        usuario.setId(1L);

        ProfissionalSaude salvo = ProfissionalSaude.builder()
                .id(10L)
                .nome("Ana")
                .usuario(usuario)
                .build();

        when(usuarioRepository.findByUsername("ana.user"))
                .thenReturn(Optional.of(usuario));

        when(profissionalRepository.save(any(ProfissionalSaude.class)))
                .thenReturn(salvo);

        ProfissionalSaude resultado = profissionalService.criar(dto);

        assertNotNull(resultado);
        assertEquals(10L, resultado.getId());
        assertEquals("Ana", resultado.getNome());
        verify(profissionalRepository, times(1)).save(any());
    }

    @Test
    void deveFalharAoCriarQuandoUsuarioNaoExiste() {
        ProfissionalSaudeDTO dto = new ProfissionalSaudeDTO();
        dto.setUsuarioUsername("naoExiste");

        when(usuarioRepository.findByUsername("naoExiste"))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> profissionalService.criar(dto));
    }

    @Test
    void deveAtualizarProfissionalComSucesso() {
        ProfissionalSaude existente = new ProfissionalSaude();
        existente.setId(1L);

        ProfissionalSaudeDTO dto = new ProfissionalSaudeDTO();
        dto.setNome("Novo Nome");
        dto.setDocumento("999");
        dto.setArea(AreaProfissionalSaudeEnum.MEDICINA);
        dto.setEspecialidade("Cardiologia");
        dto.setUsuarioUsername("user123");

        Usuario usuario = new Usuario();
        usuario.setId(50L);

        when(profissionalRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        when(usuarioRepository.findByUsername("user123"))
                .thenReturn(Optional.of(usuario));

        when(profissionalRepository.save(existente))
                .thenReturn(existente);

        ProfissionalSaude resultado = profissionalService.atualizar(1L, dto);

        assertEquals("Novo Nome", resultado.getNome());
        assertEquals("999", resultado.getDocumento());
        assertEquals(AreaProfissionalSaudeEnum.MEDICINA, resultado.getArea());
        assertEquals(usuario, resultado.getUsuario());
    }

    @Test
    void deveFalharAoAtualizarProfissionalNaoExistente() {
        when(profissionalRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> profissionalService.atualizar(1L, new ProfissionalSaudeDTO()));
    }

    @Test
    void deveFalharAoAtualizarQuandoUsuarioNaoExiste() {
        ProfissionalSaude existente = new ProfissionalSaude();
        existente.setId(1L);

        ProfissionalSaudeDTO dto = new ProfissionalSaudeDTO();
        dto.setUsuarioUsername("naoExiste");

        when(profissionalRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        when(usuarioRepository.findByUsername("naoExiste"))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> profissionalService.atualizar(1L, dto));
    }

    @Test
    void deveAtivarProfissional() {
        ProfissionalSaude profissional = new ProfissionalSaude();
        profissional.setId(1L);
        profissional.setAtivo(false);

        AtivacaoProfissionalSaudeDTO dto = new AtivacaoProfissionalSaudeDTO();
        dto.setAtivo(true);

        when(profissionalRepository.findById(1L))
                .thenReturn(Optional.of(profissional));

        profissionalService.ativar(1L, dto);

        assertTrue(profissional.getAtivo());
        verify(profissionalRepository, times(1)).save(profissional);
    }

    @Test
    void deveFalharAoAtivarProfissionalNaoExistente() {
        when(profissionalRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> profissionalService.ativar(1L, new AtivacaoProfissionalSaudeDTO()));
    }

    @Test
    void deveBuscarPorIdComSucesso() {
        ProfissionalSaude p = new ProfissionalSaude();
        p.setId(1L);

        when(profissionalRepository.findByIdAndAtivoTrue(1L))
                .thenReturn(Optional.of(p));

        ProfissionalSaude result = profissionalService.buscarPorId(1L);

        assertEquals(1L, result.getId());
    }

    @Test
    void deveFalharAoBuscarPorId() {
        when(profissionalRepository.findByIdAndAtivoTrue(1L))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> profissionalService.buscarPorId(1L));
    }

    @Test
    void deveListarSomenteAtivos() {
        when(profissionalRepository.findAllByAtivoTrue())
                .thenReturn(Arrays.asList(new ProfissionalSaude(), new ProfissionalSaude()));

        List<ProfissionalSaude> lista = profissionalService.listar(false);

        assertEquals(2, lista.size());
    }

    @Test
    void deveListarTodosQuandoIncluirDeletados() {
        when(profissionalRepository.findAll())
                .thenReturn(Arrays.asList(new ProfissionalSaude(), new ProfissionalSaude(), new ProfissionalSaude()));

        List<ProfissionalSaude> lista = profissionalService.listar(true);

        assertEquals(3, lista.size());
    }

    @Test
    void deveDeletarProfissional() {
        ProfissionalSaude existente = ProfissionalSaude.builder()
                .id(1L)
                .nome("Teste")
                .documento("123")
                .area(AreaProfissionalSaudeEnum.MEDICINA)
                .especialidade("Cardio")
                .usuario(new Usuario())
                .build();

        when(profissionalRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        profissionalService.deletar(1L);

        verify(profissionalRepository, times(1)).save(any(ProfissionalSaude.class));
    }

    @Test
    void deveFalharAoDeletarProfissionalNaoExistente() {
        when(profissionalRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> profissionalService.deletar(1L));
    }

    @Test
    void deveBuscarPorArea() {
        when(profissionalRepository.findByAreaAndAtivoTrue(AreaProfissionalSaudeEnum.MEDICINA))
                .thenReturn(Arrays.asList(new ProfissionalSaude(), new ProfissionalSaude()));

        List<ProfissionalSaude> lista = profissionalService.buscarPorArea(AreaProfissionalSaudeEnum.MEDICINA);

        assertEquals(2, lista.size());
    }
}
