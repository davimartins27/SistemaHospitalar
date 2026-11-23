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

@RestController
@RequestMapping("/consultas")
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    @GetMapping
    public List<Consulta> listar(@RequestParam(required = false) SituacaoConsulta situacao) {
        if (situacao != null) {
            return consultaService.listarPorSituacao(situacao);
        }
        return consultaService.listar();
    }

    @GetMapping("/atendimentos")
    public List<Atendimento> listarTodosAtendimentos() {
        return consultaService.listarTodosAtendimentos();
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
