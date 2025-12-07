package br.com.sgshs.service;

import br.com.sgshs.dtos.ReceitaDTO;
import br.com.sgshs.entity.Consulta;
import br.com.sgshs.entity.Paciente;
import br.com.sgshs.entity.ProfissionalSaude;
import br.com.sgshs.entity.Receita;
import br.com.sgshs.repository.PacienteRepository;
import br.com.sgshs.repository.ProfissionalRepository;
import br.com.sgshs.repository.ReceitaRepository;
import br.com.sgshs.utils.MergeUtils;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReceitaService {

    private final ReceitaRepository receitaRepository;
    private final PacienteRepository pacienteRepository;
    private final ProfissionalRepository profissionalRepository;

    public ReceitaService(ReceitaRepository receitaRepository, PacienteRepository pacienteRepository, ProfissionalRepository profissionalRepository) {
        this.receitaRepository = receitaRepository;
        this.pacienteRepository = pacienteRepository;
        this.profissionalRepository = profissionalRepository;
    }

    public Receita criar(ReceitaDTO receitaDTO) {
        Paciente paciente = pacienteRepository.findById(receitaDTO.getPacienteId())
                .orElseThrow(() -> new EntityNotFoundException("Paciente não encontrado"));

        ProfissionalSaude profissionalSaude = profissionalRepository.findById(receitaDTO.getProfissionalId())
                .orElseThrow(() -> new EntityNotFoundException("Profissional não encontrado"));

        Receita receita = Receita.builder()
                .profissional(profissionalSaude)
                .paciente(paciente)
                .dataEmissao(receitaDTO.getDataEmissao())
                .validade(receitaDTO.getValidade())
                .medicamentos(receitaDTO.getMedicamentos())
                .build();

        return receitaRepository.save(receita);
    }

    public Receita buscarPorId(Long id) {
        return receitaRepository.findById(id).orElseThrow();
    }

    public List<Receita> listar(){
        return receitaRepository.findAll();
    }

    public Receita atualizar(Long id, ReceitaDTO novosDados) {
        Receita existente = receitaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Exame não encontrado"));

        Paciente paciente = pacienteRepository.findById(novosDados.getPacienteId())
                .orElseThrow(() -> new EntityNotFoundException("Paciente não encontrado"));

        ProfissionalSaude profissionalSaude = profissionalRepository.findById(novosDados.getProfissionalId())
                .orElseThrow(() -> new EntityNotFoundException("Profissional não encontrado"));

        existente.setPaciente(paciente);
        existente.setProfissional(profissionalSaude);
        existente.setDataEmissao(novosDados.getDataEmissao());
        existente.setValidade(novosDados.getValidade());
        existente.setMedicamentos(novosDados.getMedicamentos());

        MergeUtils.merge(novosDados, existente);

        return receitaRepository.save(existente);
    }
}
