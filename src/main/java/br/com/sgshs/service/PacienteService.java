package br.com.sgshs.service;

import br.com.sgshs.dtos.PacienteDTO;
import br.com.sgshs.entity.Paciente;
import br.com.sgshs.entity.Usuario;
import br.com.sgshs.repository.PacienteRepository;
import br.com.sgshs.repository.UsuarioRepository;
import br.com.sgshs.utils.MergeUtils;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static br.com.sgshs.utils.CpfUtils.isValidCPF;

@Service
public class PacienteService {

    
    private final PacienteRepository pacienteRepository;

    
    private final UsuarioRepository usuarioRepository;

    public PacienteService(PacienteRepository pacienteRepository, UsuarioRepository usuarioRepository) {
        this.pacienteRepository = pacienteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Paciente criar(PacienteDTO pacienteDTO) {
        Usuario usuario = usuarioRepository.findByUsername(pacienteDTO.getUsuarioUsername())
                .orElseThrow(() -> new NoSuchElementException("Usuário informado não existe"));

        if (!isValidCPF(pacienteDTO.getCpf())) {
            throw new IllegalArgumentException("CPF inválido");
        }

        Optional<Paciente> pacienteDb = pacienteRepository.findByCpf(pacienteDTO.getCpf());
        if (pacienteDb.isPresent()) {
            throw new NoSuchElementException("Paciente já cadastrado.");
        }
        Paciente paciente = Paciente.builder()
                .cpf(pacienteDTO.getCpf())
                .nome(pacienteDTO.getNome())
                .dataNascimento(pacienteDTO.getDataNascimento())
                .endereco(pacienteDTO.getEndereco())
                .usuario(usuario)
                .telefone(pacienteDTO.getTelefone())
                .build();

        return pacienteRepository.save(paciente);
    }


    public Paciente buscarPorId(Long id) {
        return pacienteRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Paciente não encontrado"));
    }

    public Paciente buscarPorCpf(String cpf) {
        return pacienteRepository.findByCpf(cpf).orElseThrow(() -> new EntityNotFoundException("Paciente não encontrado"));
    }

    public List<Paciente> listar() {
        return pacienteRepository.findAll();
    }

    public Paciente atualizar(Long id, PacienteDTO dto) {

        Paciente existente = pacienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Paciente não encontrado"));
        dto.setCpf(null);

        if (dto.getUsuarioUsername() != null) {
            Usuario usuario = usuarioRepository.findByUsername(dto.getUsuarioUsername())
                    .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado"));
            existente.setUsuario(usuario);
        }
        MergeUtils.merge(dto, existente);

        return pacienteRepository.save(existente);
    }
}
