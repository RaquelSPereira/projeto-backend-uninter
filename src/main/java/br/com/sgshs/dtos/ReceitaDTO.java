package br.com.sgshs.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ReceitaDTO {

    @NotNull
    private Long pacienteId;

    @NotNull
    private Long profissionalId;

    @NotNull
    private LocalDate dataEmissao;

    @NotNull
    private LocalDate validade;

    @NotNull
    private String medicamentos;
}
