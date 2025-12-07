package br.com.sgshs.controller;

import br.com.sgshs.dtos.PacienteDTO;
import br.com.sgshs.entity.Paciente;
import br.com.sgshs.service.PacienteService;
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
@RequestMapping("/api/pacientes")
@Tag(name = "Pacientes", description = "Gerenciamento de pacientes")
public class PacienteController {

    private final PacienteService pacienteService;

    public PacienteController(PacienteService pacienteService) {
        this.pacienteService = pacienteService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PACIENTE','ADMIN','PROFISSIONAL')")
    @Operation(
            summary = "Criar paciente",
            description = "Cria um novo paciente no sistema",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Paciente criado com sucesso",
                            content = @Content(schema = @Schema(implementation = Paciente.class))
                    )
            }
    )
    public ResponseEntity<Paciente> criar(@Valid @RequestBody PacienteDTO pacienteDTO) {
        Paciente created = pacienteService.criar(pacienteDTO);
        return ResponseEntity.status(201).body(created);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFISSIONAL')")
    @Operation(
            summary = "Buscar paciente por ID",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Paciente encontrado",
                            content = @Content(schema = @Schema(implementation = Paciente.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Paciente não encontrado")
            }
    )
    public ResponseEntity<Paciente> buscar(@PathVariable("id") Long id) {
        return ResponseEntity.ok(pacienteService.buscarPorId(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFISSIONAL')")
    @Operation(
            summary = "Listar pacientes",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Lista de pacientes",
                            content = @Content(schema = @Schema(implementation = Paciente.class))
                    )
            }
    )
    public ResponseEntity<List<Paciente>> listar() {
        return ResponseEntity.ok(pacienteService.listar());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFISSIONAL')")
    @Operation(
            summary = "Atualizar paciente",
            description = "Atualiza os dados de um paciente pelo ID",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Paciente atualizado",
                            content = @Content(schema = @Schema(implementation = Paciente.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Paciente não encontrado")
            }
    )
    public ResponseEntity<Paciente> atualizar(
            @PathVariable("id") Long id,
            @Valid @RequestBody PacienteDTO pacienteRequest
    ) {
        return ResponseEntity.ok(pacienteService.atualizar(id, pacienteRequest));
    }

}
