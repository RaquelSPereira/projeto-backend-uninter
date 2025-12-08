package br.com.sgshs.controller;

import br.com.sgshs.dtos.ProntuarioDTO;
import br.com.sgshs.entity.Prontuario;
import br.com.sgshs.service.ProntuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prontuario")
@Tag(name = "Prontuários", description = "Gerenciamento dos prontuários dos pacientes")
public class ProntuarioController {

    private final ProntuarioService prontuarioService;

    public ProntuarioController(ProntuarioService prontuarioService) {
        this.prontuarioService = prontuarioService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROFISSIONAL')")
    @Operation(
            summary = "Criar um prontuário",
            description = "Cria um novo prontuário para o paciente",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Prontuário criado com sucesso",
                            content = @Content(schema = @Schema(implementation = Prontuario.class))
                    )
            }
    )
    public ResponseEntity<Prontuario> criar(@Valid @RequestBody ProntuarioDTO prontuario) {
        Prontuario criado = prontuarioService.criar(prontuario);
        return ResponseEntity.ok(criado);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PROFISSIONAL')")
    @Operation(
            summary = "Buscar prontuário por ID",
            description = "Retorna um prontuário específico pelo seu identificador",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Prontuário encontrado",
                            content = @Content(schema = @Schema(implementation = Prontuario.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Prontuário não encontrado")
            }
    )
    public ResponseEntity<Prontuario> buscar(@PathVariable("id") Long id) {
        return ResponseEntity.ok(prontuarioService.buscarPorId(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROFISSIONAL')")
    @Operation(
            summary = "Listar prontuários",
            description = "Retorna todos os prontuários cadastrados",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Lista de prontuários",
                            content = @Content(schema = @Schema(implementation = Prontuario.class))
                    )
            }
    )
    public ResponseEntity<List<Prontuario>> listar() {
        return ResponseEntity.ok(prontuarioService.listar());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PROFISSIONAL')")
    @Operation(
            summary = "Atualizar prontuário",
            description = "Atualiza os dados de um prontuário existente",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Prontuário atualizado com sucesso",
                            content = @Content(schema = @Schema(implementation = Prontuario.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Prontuário não encontrado")
            }
    )
    public ResponseEntity<Prontuario> atualizar(
            @PathVariable("id") Long id,
            @Valid @RequestBody ProntuarioDTO prontuario) {

        return ResponseEntity.ok(prontuarioService.atualizar(id, prontuario));
    }
}