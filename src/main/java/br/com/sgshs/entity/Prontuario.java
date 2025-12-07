package br.com.sgshs.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "prontuario")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Prontuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "consulta_id")
    private Consulta consulta;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    private LocalDateTime dataRegistro;
}
