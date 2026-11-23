package br.com.sistemahospitalar.controller;

import br.com.sistemahospitalar.enums.PrioridadeEmergencia;
import br.com.sistemahospitalar.enums.StatusEmergencia;
import br.com.sistemahospitalar.model.AtendimentoEmergencia;
import br.com.sistemahospitalar.service.AtendimentoEmergenciaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/emergencias")
public class AtendimentoEmergenciaController {

    private final AtendimentoEmergenciaService emergenciaService;

    public AtendimentoEmergenciaController(AtendimentoEmergenciaService emergenciaService) {
        this.emergenciaService = emergenciaService;
    }

    @GetMapping
    public List<AtendimentoEmergencia> listar(@RequestParam(required = false) StatusEmergencia status) {
        if (status != null) {
            return emergenciaService.listarPorStatus(status);
        }
        return emergenciaService.listar();
    }

    @GetMapping("/{id}")
    public AtendimentoEmergencia buscar(@PathVariable Long id) {
        return emergenciaService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AtendimentoEmergencia registrar(@Valid @RequestBody RegistroEmergenciaRequest request) {
        return emergenciaService.registrar(
                request.pacienteId(),
                request.profissionalId(),
                request.data(),
                request.horario(),
                request.prioridade(),
                request.motivo(),
                request.observacoes()
        );
    }

    @PutMapping("/{id}/iniciar")
    public AtendimentoEmergencia iniciar(@PathVariable Long id) {
        return emergenciaService.iniciar(id);
    }

    @PutMapping("/{id}/concluir")
    public AtendimentoEmergencia concluir(@PathVariable Long id,
                                          @RequestBody(required = false) ConclusaoEmergenciaRequest request) {
        String observacoes = request != null ? request.observacoes() : null;
        return emergenciaService.concluir(id, observacoes);
    }

    @PutMapping("/{id}/status")
    public AtendimentoEmergencia alterarStatus(@PathVariable Long id,
                                               @Valid @RequestBody AlterarStatusEmergenciaRequest request) {
        return emergenciaService.alterarStatus(id, request.status());
    }

    public record RegistroEmergenciaRequest(
            @NotNull Long pacienteId,
            @NotNull Long profissionalId,
            LocalDate data,
            LocalTime horario,
            @NotNull PrioridadeEmergencia prioridade,
            @NotBlank String motivo,
            String observacoes
    ) {
    }

    public record ConclusaoEmergenciaRequest(String observacoes) {
    }

    public record AlterarStatusEmergenciaRequest(@NotNull StatusEmergencia status) {
    }
}
