package br.com.sgshs.service;

import br.com.sgshs.dtos.AtivacaoProfissionalSaudeDTO;
import br.com.sgshs.dtos.ProfissionalSaudeDTO;
import br.com.sgshs.entity.ProfissionalSaude;
import br.com.sgshs.entity.Usuario;
import br.com.sgshs.enums.AreaProfissionalSaudeEnum;
import br.com.sgshs.repository.ProfissionalRepository;
import br.com.sgshs.repository.UsuarioRepository;
import br.com.sgshs.utils.MergeUtils;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfissionalService {
    
    private  final ProfissionalRepository profissionalRepository;

    
    private final UsuarioRepository usuarioRepository;

    public ProfissionalService(ProfissionalRepository profissionalRepository, UsuarioRepository usuarioRepository) {
        this.profissionalRepository = profissionalRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public ProfissionalSaude criar(ProfissionalSaudeDTO profissionalSaudeDTO) {
        Usuario usuarioProfissional = usuarioRepository.findByUsername(profissionalSaudeDTO.getUsuarioUsername())
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado"));

        ProfissionalSaude profissionalSaude = ProfissionalSaude.builder()
                .documento(profissionalSaudeDTO.getDocumento())
                .usuario(usuarioProfissional)
                .nome(profissionalSaudeDTO.getNome())
                .area(profissionalSaudeDTO.getArea())
                .especialidade(profissionalSaudeDTO.getEspecialidade())
                .ativo(false)
                .build();

        return profissionalRepository.save(profissionalSaude);
    }

    public ProfissionalSaude atualizar(Long id, ProfissionalSaudeDTO profissionalSaudeDTO) {
        ProfissionalSaude profissionalSaudeExistente = profissionalRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Profissional não encontrado"));

        Usuario usuarioProfissional = usuarioRepository.findByUsername(profissionalSaudeDTO.getUsuarioUsername())
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado"));

        profissionalSaudeExistente.setUsuario(usuarioProfissional);
        profissionalSaudeExistente.setDocumento(profissionalSaudeDTO.getDocumento());
        profissionalSaudeExistente.setNome(profissionalSaudeDTO.getNome());
        profissionalSaudeExistente.setArea(profissionalSaudeDTO.getArea());
        profissionalSaudeExistente.setEspecialidade(profissionalSaudeDTO.getEspecialidade());

        MergeUtils.merge(profissionalSaudeDTO, profissionalSaudeExistente);

        return profissionalRepository.save(profissionalSaudeExistente);
    }

    public void ativar(Long id, AtivacaoProfissionalSaudeDTO request) {
        ProfissionalSaude profissionalSaudeExistente = profissionalRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Profissional não encontrado"));

        profissionalSaudeExistente.setAtivo(request.getAtivo());
        profissionalRepository.save(profissionalSaudeExistente);
    }


    public ProfissionalSaude buscarPorId(Long id) {
        return profissionalRepository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Profissional não encontrado"));
    }

    public List<ProfissionalSaude> listar(Boolean incluirDeletados) {
        return incluirDeletados ? profissionalRepository.findAll() : profissionalRepository.findAllByAtivoTrue();
    }

    public void deletar(Long id) {
        ProfissionalSaude profissionalSaudeExistente = profissionalRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Profissional não encontrado"));
        ProfissionalSaude profissionalSaude = ProfissionalSaude.builder()
                .id(profissionalSaudeExistente.getId())
                .nome(profissionalSaudeExistente.getNome())
                .documento(profissionalSaudeExistente.getDocumento())
                .especialidade(profissionalSaudeExistente.getEspecialidade())
                .area(profissionalSaudeExistente.getArea())
                .usuario(profissionalSaudeExistente.getUsuario())
                .build();
        profissionalRepository.save(profissionalSaude);
    }

    public List<ProfissionalSaude> buscarPorArea(AreaProfissionalSaudeEnum area){
        return profissionalRepository.findByAreaAndAtivoTrue(area);
    }
}
