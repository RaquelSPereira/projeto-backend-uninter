package br.com.sgshs.controller;

import br.com.sgshs.dtos.ReceitaDTO;
import br.com.sgshs.entity.Receita;
import br.com.sgshs.service.ReceitaService;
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
@RequestMapping("/api/receita")
@Tag(name = "Receitas", description = "Gerenciamento das receitas médicas")
public class ReceitaController {

    private final ReceitaService receitaService;

    public ReceitaController(ReceitaService receitaService) {
        this.receitaService = receitaService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROFISSIONAL')")
    @Operation(
            summary = "Criar receita",
            description = "Cria uma nova receita médica",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Receita criada com sucesso",
                            content = @Content(schema = @Schema(implementation = Receita.class))
                    )
            }
    )
    public ResponseEntity<Receita> criar(@Valid @RequestBody ReceitaDTO receita) {
        Receita criado = receitaService.criar(receita);
        return ResponseEntity.ok(criado);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PROFISSIONAL')")
    @Operation(
            summary = "Buscar receita por ID",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Receita encontrada",
                            content = @Content(schema = @Schema(implementation = Receita.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Receita não encontrada")
            }
    )
    public ResponseEntity<Receita> buscar(@PathVariable("id") Long id) {
        return ResponseEntity.ok(receitaService.buscarPorId(id));
    }

    @GetMapping
    @Operation(
            summary = "Listar receitas",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Lista de receitas",
                            content = @Content(schema = @Schema(implementation = Receita.class))
                    )
            }
    )
    public ResponseEntity<List<Receita>> listar() {
        return ResponseEntity.ok(receitaService.listar());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PROFISSIONAL')")
    @Operation(
            summary = "Atualizar receita",
            description = "Atualiza os dados de uma receita existente",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Receita atualizada com sucesso",
                            content = @Content(schema = @Schema(implementation = Receita.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Receita não encontrada")
            }
    )
    public ResponseEntity<Receita> atualizar(
            @PathVariable("id") Long id,
            @Valid @RequestBody ReceitaDTO receita) {

        return ResponseEntity.ok(receitaService.atualizar(id, receita));
    }
}
