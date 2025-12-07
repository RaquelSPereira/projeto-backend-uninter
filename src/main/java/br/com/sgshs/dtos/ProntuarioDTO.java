package br.com.sgshs.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProntuarioDTO {
    @NotNull
    private Long consultaId;

    @NotNull
    private String descricao;

    @NotNull
    private LocalDateTime dataRegistro;
}
