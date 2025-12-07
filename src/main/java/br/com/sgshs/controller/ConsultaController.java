package br.com.sgshs.controller;

import br.com.sgshs.dtos.AtivacaoConsultaDTO;
import br.com.sgshs.dtos.ConsultaDTO;
import br.com.sgshs.entity.Consulta;
import br.com.sgshs.service.ConsultaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consultas")
@Tag(name = "Consultas", description = "Endpoints para gerenciamento de consultas")
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PACIENTE', 'ADMIN', 'PROFISSIONAL')")
    @Operation(
            summary = "Cria uma nova consulta",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Consulta criada com sucesso",
                            content = @Content(schema = @Schema(implementation = Consulta.class))
                    )
            }
    )
    public ResponseEntity<Consulta> criar(@RequestBody ConsultaDTO request) {
        var consulta = consultaService.criar(request);
        return ResponseEntity.status(201).body(consulta);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFISSIONAL')")
    @Operation(
            summary = "Busca consulta por ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Consulta encontrada"),
                    @ApiResponse(responseCode = "404", description = "Consulta não encontrada")
            }
    )
    public ResponseEntity<Consulta> buscar(@PathVariable("id") Long id) {
        return ResponseEntity.ok(consultaService.buscarPorId(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFISSIONAL')")
    @Operation(summary = "Lista todas as consultas")
    public ResponseEntity<List<Consulta>> listar(
            @RequestParam(name = "incluirDeletados", required = false, defaultValue = "false") Boolean incluirDeletados
    ) {
        return ResponseEntity.ok(consultaService.listar(incluirDeletados));
    }

    @GetMapping("/paciente/{cpf}")
    @PreAuthorize("hasAnyRole('PACIENTE', 'ADMIN', 'PROFISSIONAL')")
    @Operation(summary = "Lista consultas por CPF do paciente")
    public ResponseEntity<List<Consulta>> buscarPorPacienteCpf(@PathVariable ("cpf") String cpf) {
        return ResponseEntity.ok(consultaService.buscarPorPacienteCpf(cpf));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFISSIONAL')")
    @Operation(summary = "Atualiza uma consulta existente")
    public ResponseEntity<Consulta> atualizar(
            @PathVariable("id") Long id,
            @RequestBody Consulta request
    ) {
        return ResponseEntity.ok(consultaService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFISSIONAL')")
    @Operation(summary = "Deleta uma consulta por ID")
    @ApiResponse(responseCode = "204", description = "Consulta excluída com sucesso")
    public ResponseEntity<Void> deletar(@PathVariable("id") Long id) {
        consultaService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    @Operation(summary = "Agendar/Cancelar uma consulta")
    public ResponseEntity<String> ativar(
            @PathVariable("id") Long id,
            @RequestBody AtivacaoConsultaDTO request
    ) {
        consultaService.cancelar(id, request);
        return ResponseEntity.ok("Consulta Agendada/Cancelada com sucesso!");
    }
}
