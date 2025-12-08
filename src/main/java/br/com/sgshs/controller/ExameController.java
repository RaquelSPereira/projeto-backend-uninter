package br.com.sgshs.controller;

import br.com.sgshs.dtos.ExameDTO;
import br.com.sgshs.entity.Exame;
import br.com.sgshs.service.ExameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exames")
@Tag(name = "Exames", description = "Endpoints de gerenciamento de exames")
public class ExameController {

    private final ExameService exameService;

    public ExameController(ExameService exameService) {
        this.exameService = exameService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFISSIONAL', 'PACIENTE')")
    @Operation(summary = "Cria um novo exame")
    public ResponseEntity<Exame> criar(@RequestBody ExameDTO exame) {
        var novoExame = exameService.criar(exame);
        return ResponseEntity.status(201).body(novoExame);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFISSIONAL')")
    @Operation(summary = "Busca um exame pelo ID")
    public ResponseEntity<Exame> buscar(@PathVariable("id") Long id) {
        return ResponseEntity.ok(exameService.buscarPorId(id));
    }

    @GetMapping("/paciente/{cpf}")
    @PreAuthorize("hasAnyRole('PACIENTE', 'ADMIN', 'PROFISSIONAL')")
    @Operation(summary = "Busca exames pelo CPF do paciente")
    public ResponseEntity<List<Exame>> buscarPorPacienteCpf(@PathVariable("cpf") String cpf) {
        return ResponseEntity.ok(exameService.buscarPorPacienteCpf(cpf));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lista todos os exames")
    public ResponseEntity<List<Exame>> listar() {
        return ResponseEntity.ok(exameService.listar());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFISSIONAL')")
    @Operation(summary = "Atualiza um exame pelo ID")
    public ResponseEntity<Exame> atualizar(@PathVariable("id") Long id, @RequestBody Exame exame) {
        return ResponseEntity.ok(exameService.atualizar(id, exame));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFISSIONAL')")
    @Operation(summary = "Remove um exame pelo ID")
    @ApiResponse(responseCode = "204", description = "Exame excluído com sucesso")
    public ResponseEntity<Void> deletar(@PathVariable("id") Long id) {
        exameService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
