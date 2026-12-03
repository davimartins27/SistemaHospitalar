package br.com.sistemahospitalar.controller;

import br.com.sistemahospitalar.enums.SituacaoInternacao;
import br.com.sistemahospitalar.model.Internacao;
import br.com.sistemahospitalar.service.InternacaoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;

@RestController
@RequestMapping("/internacoes")
public class InternacaoController {

    private final InternacaoService internacaoService;

    public InternacaoController(InternacaoService internacaoService) {
        this.internacaoService = internacaoService;
    }

    @GetMapping
    public List<Internacao> listar(@RequestParam(required = false) Boolean ativas,
                                   @RequestParam(required = false) Long pacienteId) {
        Predicate<Internacao> criterio = i -> true;
        if (Boolean.TRUE.equals(ativas)) {
            criterio = criterio.and(i -> i.getSituacao() == SituacaoInternacao.ATIVA);
        }
        if (pacienteId != null) {
            criterio = criterio.and(i -> i.getPaciente().getId().equals(pacienteId));
        }
        return internacaoService.filtrarInternacoes(criterio);
    }

    @GetMapping("/{id}")
    public Internacao buscar(@PathVariable Long id) {
        return internacaoService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Internacao registrar(@Valid @RequestBody RegistroInternacaoRequest request) {
        return internacaoService.registrar(
                request.pacienteId(),
                request.profissionalId(),
                request.quartoId(),
                request.dataEntrada(),
                request.dataPrevistaAlta(),
                request.observacoes()
        );
    }

    @PostMapping("/{id}/alta")
    public Internacao registrarAlta(@PathVariable Long id) {
        return internacaoService.registrarAlta(id);
    }

    @PutMapping("/{id}/observacoes")
    public Internacao atualizarObservacoes(@PathVariable Long id,
                                           @Valid @RequestBody ObservacoesInternacaoRequest request) {
        return internacaoService.atualizarObservacoes(id, request.observacoes());
    }

    public record RegistroInternacaoRequest(
            @NotNull Long pacienteId,
            @NotNull Long profissionalId,
            @NotNull Long quartoId,
            @NotNull LocalDate dataEntrada,
            LocalDate dataPrevistaAlta,
            String observacoes
    ) {
    }

    public record ObservacoesInternacaoRequest(@NotBlank String observacoes) {
    }
}
