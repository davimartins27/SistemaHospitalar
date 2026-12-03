package br.com.sistemahospitalar.controller;

import br.com.sistemahospitalar.service.IndicadoresService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/indicadores")
public class IndicadoresController {

    private final IndicadoresService indicadoresService;

    public IndicadoresController(IndicadoresService indicadoresService) {
        this.indicadoresService = indicadoresService;
    }

    @GetMapping("/consultas-periodo")
    public Map<String, Object> consultasNoPeriodo(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return indicadoresService.consultasNoPeriodo(inicio, fim);
    }

    @GetMapping("/atendimentos-por-modalidade")
    public Map<String, Long> atendimentosPorModalidade() {
        return indicadoresService.atendimentosPorModalidade();
    }

    @GetMapping("/quartos")
    public Map<String, Long> disponibilidadeQuartos() {
        return indicadoresService.disponibilidadeQuartos();
    }

    @GetMapping("/atendimentos-por-profissional")
    public Map<String, Long> atendimentosPorProfissional() {
        return indicadoresService.atendimentosPorProfissional();
    }

    @GetMapping("/resumo")
    public Map<String, Object> resumoGerencial(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return indicadoresService.resumoGerencial(inicio, fim);
    }
}
