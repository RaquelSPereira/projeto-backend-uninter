package br.com.sgshs.service;

import br.com.sgshs.dtos.ExameDTO;
import br.com.sgshs.entity.Exame;
import br.com.sgshs.entity.Paciente;
import br.com.sgshs.entity.ProfissionalSaude;
import br.com.sgshs.repository.ExameRepository;
import br.com.sgshs.utils.MergeUtils;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExameService {
    
    
    private final ExameRepository exameRepository;

    
    private final PacienteService pacienteService;

    
    private final ProfissionalService profissionalService;

    public ExameService(ExameRepository exameRepository, PacienteService pacienteService, ProfissionalService profissionalService) {
        this.exameRepository = exameRepository;
        this.pacienteService = pacienteService;
        this.profissionalService = profissionalService;
    }

    public Exame criar(ExameDTO exameDTO) {
        Paciente paciente = pacienteService.buscarPorId(exameDTO.getPacienteId());
        ProfissionalSaude profissionalSaude = profissionalService.buscarPorId(Long.valueOf(exameDTO.getProfissionalId()));

        Exame exame = Exame.builder()
                .exame(exameDTO.getExame())
                .paciente(paciente)
                .profissional(profissionalSaude)
                .dataEmissao(exameDTO.getDataEmissao())
                .data(exameDTO.getData())
                .hora(exameDTO.getHora())
                .build();

        return exameRepository.save(exame);
    }

    public Exame buscarPorId(Long id) {
        return exameRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Nenhum exame encontrado para este ID."));
    }

    public List<Exame> buscarPorPacienteCpf(String pacienteCpf){
        Paciente paciente = pacienteService.buscarPorCpf(pacienteCpf);
        return exameRepository.findByPacienteId(paciente.getId()).filter(list -> !list.isEmpty())
                .orElseThrow(() -> new EntityNotFoundException("Nenhum exame encontrado para este paciente."));
    }

    public List<Exame> listar() {
        return exameRepository.findAll();
    }

    public Exame atualizar(Long id, Exame novosDados) {
        Exame existente = exameRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Exame não encontrado"));

        MergeUtils.merge(novosDados, existente);

        return exameRepository.save(existente);
    }

    public void deletar(Long id) {
        exameRepository.deleteById(id);
    }


}
