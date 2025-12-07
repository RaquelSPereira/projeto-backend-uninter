package br.com.sgshs.service;

import br.com.sgshs.dtos.ProntuarioDTO;
import br.com.sgshs.entity.Consulta;
import br.com.sgshs.entity.Prontuario;
import br.com.sgshs.repository.ConsultaRepository;
import br.com.sgshs.repository.ProntuarioRepository;
import br.com.sgshs.utils.MergeUtils;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProntuarioService {

    private final ProntuarioRepository prontuarioRepository;
    private final ConsultaRepository consultaRepository;

    public ProntuarioService(ProntuarioRepository prontuarioRepository, ConsultaRepository consultaRepository) {
        this.prontuarioRepository = prontuarioRepository;
        this.consultaRepository = consultaRepository;
    }

    public Prontuario criar(ProntuarioDTO consultaDTO) {
        Consulta consulta = consultaRepository.findById(consultaDTO.getConsultaId())
                .orElseThrow(() -> new EntityNotFoundException("Consulta não encontrada"));

        Prontuario prontuario = Prontuario.builder()
                .consulta(consulta)
                .descricao(consultaDTO.getDescricao())
                .dataRegistro(consultaDTO.getDataRegistro())
                .build();
        return prontuarioRepository.save(prontuario);
    }

    public Prontuario buscarPorId(Long id) {
        return prontuarioRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Prontuário não encontrado"));
    }

    public List<Prontuario> listar(){
        return prontuarioRepository.findAll();
    }

    public Prontuario atualizar(Long id, ProntuarioDTO novosDados) {
        Prontuario existente = prontuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Exame não encontrada"));

        MergeUtils.merge(novosDados, existente);

        return prontuarioRepository.save(existente);
    }


}
