package br.com.sistemahospitalar.controller;

import br.com.sistemahospitalar.enums.StatusProcedimento;
import br.com.sistemahospitalar.model.ProcedimentoCirurgico;
import br.com.sistemahospitalar.service.ProcedimentoCirurgicoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/procedimentos-cirurgicos")
public class ProcedimentoCirurgicoController {

    private final ProcedimentoCirurgicoService procedimentoService;

    public ProcedimentoCirurgicoController(ProcedimentoCirurgicoService procedimentoService) {
        this.procedimentoService = procedimentoService;
    }

    @GetMapping
    public List<ProcedimentoCirurgico> listar(@RequestParam(required = false) StatusProcedimento status) {
        if (status != null) {
            return procedimentoService.listarPorStatus(status);
        }
        return procedimentoService.listar();
    }

    @GetMapping("/{id}")
    public ProcedimentoCirurgico buscar(@PathVariable Long id) {
        return procedimentoService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProcedimentoCirurgico agendar(@Valid @RequestBody AgendamentoProcedimentoRequest request) {
        return procedimentoService.agendar(
                request.pacienteId(),
                request.cirurgiaoId(),
                request.dataHoraPrevista(),
                request.descricao(),
                request.tipoCirurgia(),
                request.salaCirurgica(),
                request.observacoesPreOperatorias(),
                request.observacoes()
        );
    }

    @PutMapping("/{id}/iniciar")
    public ProcedimentoCirurgico iniciar(@PathVariable Long id) {
        return procedimentoService.iniciar(id);
    }

    @PutMapping("/{id}/concluir")
    public ProcedimentoCirurgico concluir(@PathVariable Long id,
                                          @RequestBody(required = false) ConclusaoProcedimentoRequest request) {
        String observacoesPos = request != null ? request.observacoesPosOperatorias() : null;
        return procedimentoService.concluir(id, observacoesPos);
    }

    @PutMapping("/{id}/cancelar")
    public ProcedimentoCirurgico cancelar(@PathVariable Long id) {
        return procedimentoService.cancelar(id);
    }

    @PutMapping("/{id}/status")
    public ProcedimentoCirurgico alterarStatus(@PathVariable Long id,
                                               @Valid @RequestBody AlterarStatusProcedimentoRequest request) {
        return procedimentoService.alterarStatus(id, request.status());
    }

    public record AgendamentoProcedimentoRequest(
            @NotNull Long pacienteId,
            @NotNull Long cirurgiaoId,
            @NotNull LocalDateTime dataHoraPrevista,
            @NotBlank String descricao,
            @NotBlank String tipoCirurgia,
            @NotBlank String salaCirurgica,
            String observacoesPreOperatorias,
            String observacoes
    ) {
    }

    public record ConclusaoProcedimentoRequest(String observacoesPosOperatorias) {
    }

    public record AlterarStatusProcedimentoRequest(@NotNull StatusProcedimento status) {
    }
}
