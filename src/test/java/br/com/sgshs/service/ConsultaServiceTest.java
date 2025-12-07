package br.com.sgshs.service;

import br.com.sgshs.dtos.AtivacaoConsultaDTO;
import br.com.sgshs.dtos.ConsultaDTO;
import br.com.sgshs.entity.Consulta;
import br.com.sgshs.entity.Paciente;
import br.com.sgshs.entity.ProfissionalSaude;
import br.com.sgshs.enums.StatusDaConsultaEnum;
import br.com.sgshs.enums.TipoDeConsultaEnum;
import br.com.sgshs.repository.ConsultaRepository;
import br.com.sgshs.utils.MergeUtils;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsultaServiceTest {

    @Mock
    private ConsultaRepository consultaRepository;

    @Mock
    private PacienteService pacienteService;

    @Mock
    private ProfissionalService profissionalService;

    @InjectMocks
    private ConsultaService consultaService;


    @Test
    void deveCriarConsulta() {
        ConsultaDTO dto = new ConsultaDTO();
        dto.setPacienteId(1L);
        dto.setProfissionalId(2L);
        dto.setTipo("ONLINE");
        dto.setData(LocalDate.now());
        dto.setHora(LocalTime.now());

        Paciente paciente = new Paciente();
        paciente.setId(1L);

        ProfissionalSaude profissional = new ProfissionalSaude();
        profissional.setId(2L);

        when(pacienteService.buscarPorId(1L)).thenReturn(paciente);
        when(profissionalService.buscarPorId(2L)).thenReturn(profissional);
        when(consultaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Consulta criada = consultaService.criar(dto);

        Assertions.assertNotNull(criada);
        Assertions.assertEquals(StatusDaConsultaEnum.AGENDADA, criada.getStatus());
        Assertions.assertEquals(TipoDeConsultaEnum.ONLINE, criada.getTipo());
        Assertions.assertNotNull(criada.getLink());
    }


    @Test
    void deveBuscarPorId() {
        Consulta consulta = new Consulta();
        consulta.setId(10L);

        when(consultaRepository.findByIdAndAtivaTrue(10L))
                .thenReturn(Optional.of(consulta));

        Consulta encontrada = consultaService.buscarPorId(10L);

        Assertions.assertEquals(10L, encontrada.getId());
    }

    @Test
    void deveLancarExcecaoAoBuscarPorIdInexistente() {
        when(consultaRepository.findByIdAndAtivaTrue(100L))
                .thenReturn(Optional.empty());

        Assertions.assertThrows(EntityNotFoundException.class,
                () -> consultaService.buscarPorId(100L));
    }


    @Test
    void deveBuscarPorPacienteCpf() {
        Paciente paciente = new Paciente();
        paciente.setId(5L);
        paciente.setCpf("123");

        List<Consulta> consultas = List.of(new Consulta(), new Consulta());

        when(pacienteService.buscarPorCpf("123")).thenReturn(paciente);
        when(consultaRepository.findByPacienteIdAndAtivaTrue(5L))
                .thenReturn(Optional.of(consultas));

        List<Consulta> result = consultaService.buscarPorPacienteCpf("123");

        Assertions.assertEquals(2, result.size());
    }

    @Test
    void deveLancarExcecaoAoBuscarConsultaPorPacienteSemResultados() {
        Paciente paciente = new Paciente();
        paciente.setId(7L);

        when(pacienteService.buscarPorCpf("123")).thenReturn(paciente);
        when(consultaRepository.findByPacienteIdAndAtivaTrue(7L))
                .thenReturn(Optional.of(Collections.emptyList()));

        Assertions.assertThrows(EntityNotFoundException.class,
                () -> consultaService.buscarPorPacienteCpf("123"));
    }


    @Test
    void deveListarSomenteAtivas() {
        when(consultaRepository.findAllByAtivaTrue())
                .thenReturn(List.of(new Consulta()));

        List<Consulta> result = consultaService.listar(false);

        Assertions.assertEquals(1, result.size());
    }

    @Test
    void deveListarIncluindoInativas() {
        when(consultaRepository.findAll())
                .thenReturn(List.of(new Consulta(), new Consulta()));

        List<Consulta> result = consultaService.listar(true);

        Assertions.assertEquals(2, result.size());
    }


    @Test
    void deveAtualizarConsulta() {
        MockedStatic<MergeUtils> mergeMock = Mockito.mockStatic(MergeUtils.class);

        try {
            mergeMock.when(() -> MergeUtils.merge(any(), any()))
                    .thenAnswer(inv -> inv.getArgument(0));

            Consulta existente = new Consulta();
            existente.setId(1L);
            existente.setStatus(StatusDaConsultaEnum.AGENDADA);

            Consulta novosDados = new Consulta();
            novosDados.setStatus(StatusDaConsultaEnum.CANCELADA);

            when(consultaRepository.findById(1L)).thenReturn(Optional.of(existente));
            when(consultaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Consulta atualizado = consultaService.atualizar(1L, novosDados);

            Assertions.assertEquals(StatusDaConsultaEnum.AGENDADA, atualizado.getStatus());

        } finally {
            mergeMock.close();
        }
    }


    @Test
    void deveDeletarConsulta() {
        Consulta consulta = new Consulta();
        consulta.setId(3L);
        consulta.setAtiva(true);

        when(consultaRepository.findById(3L))
                .thenReturn(Optional.of(consulta));

        consultaService.deletar(3L);

        verify(consultaRepository).save(argThat(c ->
                c.getId().equals(3L)
        ));
    }


    @Test
    void deveCancelarConsulta() {
        Consulta consulta = new Consulta();
        consulta.setId(4L);
        consulta.setStatus(StatusDaConsultaEnum.AGENDADA);

        AtivacaoConsultaDTO dto = new AtivacaoConsultaDTO();
        dto.setAtiva(false);

        when(consultaRepository.findById(4L)).thenReturn(Optional.of(consulta));

        consultaService.cancelar(4L, dto);

        verify(consultaRepository).save(argThat(c ->
                c.getStatus() == StatusDaConsultaEnum.CANCELADA
        ));
    }

}
