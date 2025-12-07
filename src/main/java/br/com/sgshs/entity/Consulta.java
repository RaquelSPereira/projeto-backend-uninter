package br.com.sgshs.entity;

import br.com.sgshs.dtos.ConsultaDTO;
import br.com.sgshs.enums.StatusDaConsultaEnum;
import br.com.sgshs.enums.TipoDeConsultaEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "consulta")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Consulta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @FutureOrPresent
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate data;

    @NotNull
    @JsonFormat(pattern = "HH:mm")
    private LocalTime hora;

    @Enumerated(EnumType.STRING)
    private TipoDeConsultaEnum tipo;

    @Enumerated(EnumType.STRING)
    private StatusDaConsultaEnum status;

    private String link;

    private Boolean ativa;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "paciente_id")
    private Paciente paciente;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "profissional_id")
    private ProfissionalSaude profissional;

}
