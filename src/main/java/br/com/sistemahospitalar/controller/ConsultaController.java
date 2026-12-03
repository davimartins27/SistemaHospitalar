package br.com.sistemahospitalar.controller;

import br.com.sistemahospitalar.enums.SituacaoConsulta;
import br.com.sistemahospitalar.model.Atendimento;
import br.com.sistemahospitalar.model.Consulta;
import br.com.sistemahospitalar.service.ConsultaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Predicate;

@RestController
@RequestMapping("/consultas")
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    // Suporta filtragem combinada por situação, profissional responsável e/ou paciente via Predicate
    @GetMapping
    public List<Consulta> listar(@RequestParam(required = false) SituacaoConsulta situacao,
                                 @RequestParam(required = false) Long profissionalId,
                                 @RequestParam(required = false) Long pacienteId) {
        Predicate<Consulta> criterio = c -> true;
        if (situacao != null) {
            criterio = criterio.and(c -> c.getSituacao() == situacao);
        }
        if (profissionalId != null) {
            criterio = criterio.and(c -> c.getProfissionalResponsavel().getId().equals(profissionalId));
        }
        if (pacienteId != null) {
            criterio = criterio.and(c -> c.getPaciente().getId().equals(pacienteId));
        }
        return consultaService.filtrarConsultas(criterio);
    }

    // Listagem polimórfica de todos os atendimentos com filtros combináveis via Predicate<Atendimento>
    @GetMapping("/atendimentos")
    public List<Atendimento> listarTodosAtendimentos(@RequestParam(required = false) Long pacienteId,
                                                     @RequestParam(required = false) Long profissionalId,
                                                     @RequestParam(required = false) String situacao) {
        Predicate<Atendimento> criterio = a -> true;
        if (pacienteId != null) {
            criterio = criterio.and(a -> a.getPaciente().getId().equals(pacienteId));
        }
        if (profissionalId != null) {
            criterio = criterio.and(a -> a.getProfissionalResponsavel().getId().equals(profissionalId));
        }
        if (situacao != null && !situacao.isBlank()) {
            String sit = situacao.trim();
            criterio = criterio.and(a -> a.getSituacaoAtualTexto().equalsIgnoreCase(sit));
        }
        return consultaService.filtrarAtendimentos(criterio);
    }

    @GetMapping("/{id}")
    public Consulta buscar(@PathVariable Long id) {
        return consultaService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Consulta agendar(@Valid @RequestBody AgendamentoConsultaRequest request) {
        return consultaService.agendar(
                request.modalidade(),
                request.pacienteId(),
                request.profissionalId(),
                request.data(),
                request.horario(),
                request.motivo(),
                request.especialidade(),
                request.observacoes()
        );
    }

    @PutMapping("/{id}/situacao")
    public Consulta alterarSituacao(@PathVariable Long id,
                                    @Valid @RequestBody AlterarSituacaoRequest request) {
        return consultaService.alterarSituacao(id, request.situacao());
    }

    @PatchMapping("/{id}/situacao")
    public Consulta alterarSituacaoPatch(@PathVariable Long id,
                                         @Valid @RequestBody AlterarSituacaoRequest request) {
        return consultaService.alterarSituacao(id, request.situacao());
    }

    @PutMapping("/{id}/observacoes")
    public Consulta registrarObservacoes(@PathVariable Long id,
                                         @Valid @RequestBody ObservacoesRequest request) {
        return consultaService.registrarObservacoes(id, request.observacoes());
    }

    public record AgendamentoConsultaRequest(
            @NotBlank String modalidade,
            @NotNull Long pacienteId,
            @NotNull Long profissionalId,
            @NotNull LocalDate data,
            @NotNull LocalTime horario,
            @NotBlank String motivo,
            String especialidade,
            String observacoes
    ) {
    }

    public record AlterarSituacaoRequest(@NotNull SituacaoConsulta situacao) {
    }

    public record ObservacoesRequest(@NotBlank String observacoes) {
    }
}
