package br.com.sgshs.repository;

import br.com.sgshs.entity.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    Optional<List<Consulta>> findByPacienteIdAndAtivaTrue(Long id);
    List<Consulta> findAllByAtivaTrue();
    Optional<Consulta> findByIdAndAtivaTrue(Long id);

}
