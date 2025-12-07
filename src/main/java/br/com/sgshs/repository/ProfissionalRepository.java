package br.com.sgshs.repository;

import br.com.sgshs.entity.ProfissionalSaude;
import br.com.sgshs.enums.AreaProfissionalSaudeEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProfissionalRepository extends JpaRepository<ProfissionalSaude, Long> {

    List<ProfissionalSaude> findByAreaAndAtivoTrue(AreaProfissionalSaudeEnum area);
    List<ProfissionalSaude> findAllByAtivoTrue();
    Optional<ProfissionalSaude> findByIdAndAtivoTrue(Long id);
}
