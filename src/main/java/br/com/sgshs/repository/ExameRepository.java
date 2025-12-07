package br.com.sgshs.repository;

import br.com.sgshs.entity.Consulta;
import br.com.sgshs.entity.Exame;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExameRepository extends JpaRepository<Exame, Long> {

    Optional<List<Exame>> findByPacienteId(Long pacienteId);
}
