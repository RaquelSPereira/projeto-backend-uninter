package br.com.sgshs.controller;

import br.com.sgshs.dtos.AtivacaoProfissionalSaudeDTO;
import br.com.sgshs.dtos.ProfissionalSaudeDTO;
import br.com.sgshs.entity.Consulta;
import br.com.sgshs.entity.ProfissionalSaude;
import br.com.sgshs.enums.AreaProfissionalSaudeEnum;
import br.com.sgshs.service.ProfissionalService;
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
@RequestMapping("/api/profissionais")
@Tag(name = "Profissionais de Saúde", description = " Gerenciamento dos profissionais de saúde")
public class ProfissionalController {

    private final ProfissionalService profissionalService;

    public ProfissionalController(ProfissionalService profissionalService) {
        this.profissionalService = profissionalService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROFISSIONAL')")
    @Operation(
            summary = "Criar profissional de saúde",
            description = "Cria um novo profissional de saúde",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Profissional criado com sucesso",
                            content = @Content(schema = @Schema(implementation = ProfissionalSaude.class))
                    )
            }
    )
    public ResponseEntity<ProfissionalSaude> criar(@Valid @RequestBody ProfissionalSaudeDTO profissionalSaudeDTO) {
        ProfissionalSaude criado = profissionalService.criar(profissionalSaudeDTO);
        return ResponseEntity.status(201).body(criado);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Listar profissionais",
            description = "Retorna todos os profissionais cadastrados",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Lista de profissionais",
                            content = @Content(schema = @Schema(implementation = ProfissionalSaude.class))
                    )
            }
    )
    public ResponseEntity<List<ProfissionalSaude>> listar(
            @RequestParam(name = "incluirInativos", required = false, defaultValue = "false") Boolean incluirInativos
    ) {
        return ResponseEntity.ok(profissionalService.listar(incluirInativos));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Deletar profissional",
            description = "Remove um profissional pelo ID",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Profissional removido com sucesso"),
                    @ApiResponse(responseCode = "404", description = "Profissional não encontrado")
            }
    )
    public ResponseEntity<Void> deletar(@PathVariable("id") Long id) {
        profissionalService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{area}")
    @PreAuthorize("hasAnyRole('ADMIN','PROFISSIONAL', 'PACIENTE')")
    @Operation(
            summary = "Listar profissionais por área",
            description = "Lista profissionais de saúde filtrando pela área informada",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Lista filtrada com sucesso",
                            content = @Content(schema = @Schema(implementation = ProfissionalSaude.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Nenhum profissional encontrado")
            }
    )
    public ResponseEntity<List<ProfissionalSaude>> listarPorArea(@PathVariable("area") AreaProfissionalSaudeEnum area) {
        return ResponseEntity.ok(profissionalService.buscarPorArea(area));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFISSIONAL')")
    @Operation(summary = "Atualiza os dados de um profissional pelo ID")
    public ResponseEntity<ProfissionalSaude> atualizar(
            @PathVariable("id") Long id,
            @RequestBody ProfissionalSaudeDTO request
    ) {
        return ResponseEntity.ok(profissionalService.atualizar(id, request));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    @Operation(summary = "Ativa/desativa um profissional")
    public ResponseEntity<String> ativar(
            @PathVariable("id") Long id,
            @RequestBody AtivacaoProfissionalSaudeDTO request
    ) {
        profissionalService.ativar(id, request);
        return ResponseEntity.ok("Profissional ativado/desativado com sucesso!");
    }
}
