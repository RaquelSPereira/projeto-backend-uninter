package br.com.sgshs.dtos;

import br.com.sgshs.enums.AreaProfissionalSaudeEnum;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProfissionalSaudeDTO {

    @NotNull
    private String nome;

    @NotNull
    private String documento;

    @NotNull
    private String especialidade;

    @NotNull
    private AreaProfissionalSaudeEnum area;

    @NotNull
    private String usuarioUsername;
}
