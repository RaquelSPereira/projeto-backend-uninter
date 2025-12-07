package br.com.sgshs.entity;

import br.com.sgshs.enums.AreaProfissionalSaudeEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "profissional_saude")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProfissionalSaude {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    private String documento;

    private String especialidade;

    @Enumerated(EnumType.STRING)
    private AreaProfissionalSaudeEnum area;

    @OneToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    private Boolean ativo;
}
