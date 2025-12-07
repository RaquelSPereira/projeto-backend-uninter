package br.com.sgshs.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ExameDTO {

    @NotNull
    private Long pacienteId;

    @NotNull
    private Long profissionalId;

    @NotNull
    private LocalDate dataEmissao;

    @NotNull
    private String exame;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate data;

    @NotNull
    @JsonFormat(pattern = "HH:mm")
    private LocalTime hora;
}
