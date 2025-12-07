package br.com.sgshs.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PacienteDTO {

    @NotNull
    private String nome;

    @NotNull
    private String cpf;

    @NotNull
    private LocalDate dataNascimento;

    @NotNull
    private String telefone;

    @NotNull
    private String endereco;

    @NotNull
    private String usuarioUsername;
}
