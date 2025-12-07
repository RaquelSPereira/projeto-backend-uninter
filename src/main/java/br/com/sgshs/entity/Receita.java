package br.com.sgshs.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "receita")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Receita {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "paciente_id")
    private Paciente paciente;

    @ManyToOne
    @JoinColumn(name = "profissional_id")
    private ProfissionalSaude profissional;

    private LocalDate dataEmissao;
    private LocalDate validade;

    @Column(columnDefinition = "TEXT")
    private String medicamentos;
}
