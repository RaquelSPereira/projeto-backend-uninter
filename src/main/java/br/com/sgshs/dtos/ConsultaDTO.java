package br.com.sgshs.dtos;

import br.com.sgshs.enums.TipoDeConsultaEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ConsultaDTO {

    @NotNull
    @FutureOrPresent
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate data;
    @NotNull
    @JsonFormat(pattern = "HH:mm")
    private LocalTime hora;
    @NotNull
    private String tipo;
    @NotNull
    private Long pacienteId;
    @NotNull
    private Long profissionalId;
}
