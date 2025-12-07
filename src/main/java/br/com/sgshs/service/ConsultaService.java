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
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;


    private final PacienteService pacienteService;


    private final ProfissionalService profissionalService;

    public ConsultaService(ConsultaRepository consultaRepository, PacienteService pacienteService, ProfissionalService profissionalService) {
        this.consultaRepository = consultaRepository;
        this.pacienteService = pacienteService;
        this.profissionalService = profissionalService;
    }

    public Consulta criar(ConsultaDTO dto) {
        Paciente paciente = pacienteService.buscarPorId(dto.getPacienteId());
        ProfissionalSaude profissional = profissionalService.buscarPorId(dto.getProfissionalId());
        TipoDeConsultaEnum tipoEnum = TipoDeConsultaEnum.valueOf(dto.getTipo().toUpperCase());

        Consulta consulta = Consulta.builder()
                .data(dto.getData())
                .hora(dto.getHora())
                .tipo(tipoEnum)
                .paciente(paciente)
                .profissional(profissional)
                .status(StatusDaConsultaEnum.AGENDADA)
                .link(gerarLinkConsulta(tipoEnum))
                .build();

        return consultaRepository.save(consulta);
    }


    public Consulta buscarPorId(Long id) {
        return consultaRepository.findByIdAndAtivaTrue(id)
                .orElseThrow(
                () -> new EntityNotFoundException("Consulta não encontrada para este ID")
        );
    }

    public List<Consulta> buscarPorPacienteCpf(String pacienteCpf){
        Paciente paciente = pacienteService.buscarPorCpf(pacienteCpf);
        return consultaRepository.findByPacienteIdAndAtivaTrue(paciente.getId())
                .filter(list -> !list.isEmpty())
                .orElseThrow(() -> new EntityNotFoundException("Nenhuma consulta encontrada para este paciente."));
    }

    public List<Consulta> listar(Boolean incluirDeletados) {
        return incluirDeletados ? consultaRepository.findAll() : consultaRepository.findAllByAtivaTrue();
    }

    public Consulta atualizar(Long id, Consulta novosDados) {
        Consulta existente = consultaExiste(id);

        MergeUtils.merge(novosDados, existente);

        return consultaRepository.save(existente);
    }


    public void deletar(Long id) {
        Consulta consultaExistente = consultaExiste(id);
        Consulta consulta = Consulta.builder()
                .id(consultaExistente.getId())
                .profissional(consultaExistente.getProfissional())
                .link(consultaExistente.getLink())
                .tipo(consultaExistente.getTipo())
                .data(consultaExistente.getData())
                .hora(consultaExistente.getHora())
                .paciente(consultaExistente.getPaciente())
                .status(consultaExistente.getStatus())
                .ativa(false)
                .build();
        consultaRepository.save(consulta);
    }

    private String gerarLinkConsulta(TipoDeConsultaEnum tipo) {
        if (TipoDeConsultaEnum.ONLINE.equals(tipo)) {
            String callId = UUID.randomUUID().toString();
            return "https://meeting.sgshs/" + callId;

        } else {
            return null;
        }
    }

    private Consulta consultaExiste(Long id){
        return consultaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Consulta não encontrada"));

    }

    public void cancelar(Long id, AtivacaoConsultaDTO request) {
        Consulta consultaExistente = consultaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Consulta não encontrado"));
        if (request.getAtiva()){
            consultaExistente.setStatus(StatusDaConsultaEnum.AGENDADA);
        }else{
            consultaExistente.setStatus(StatusDaConsultaEnum.CANCELADA);

        }
        consultaRepository.save(consultaExistente);
    }

}
