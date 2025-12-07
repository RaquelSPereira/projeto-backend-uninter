package br.com.sgshs.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AtivacaoConsultaDTO {
    @NotNull
    private Boolean ativa;
}
