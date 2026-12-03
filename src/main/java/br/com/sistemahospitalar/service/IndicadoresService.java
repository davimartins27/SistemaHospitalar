package br.com.sistemahospitalar.service;

import br.com.sistemahospitalar.enums.SituacaoConsulta;
import br.com.sistemahospitalar.enums.SituacaoQuarto;
import br.com.sistemahospitalar.model.Atendimento;
import br.com.sistemahospitalar.model.Consulta;
import br.com.sistemahospitalar.model.Quarto;
import br.com.sistemahospitalar.repository.AtendimentoRepository;
import br.com.sistemahospitalar.repository.ConsultaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
public class IndicadoresService {

    private final AtendimentoRepository atendimentoRepository;
    private final ConsultaRepository consultaRepository;
    private final QuartoService quartoService;

    public IndicadoresService(AtendimentoRepository atendimentoRepository,
                              ConsultaRepository consultaRepository,
                              QuartoService quartoService) {
        this.atendimentoRepository = atendimentoRepository;
        this.consultaRepository = consultaRepository;
        this.quartoService = quartoService;
    }

    // Método genérico com Predicate<Consulta> para contagem flexível de consultas
    public long contarConsultas(Predicate<Consulta> criterio) {
        return consultaRepository.findAll().stream()
                .filter(criterio)
                .count();
    }

    // Método genérico com Predicate<Atendimento> e Function<Atendimento, String> para agrupamentos
    public Map<String, Long> agruparAtendimentos(Predicate<Atendimento> filtro,
                                                 Function<Atendimento, String> classificador) {
        return atendimentoRepository.findAll().stream()
                .filter(filtro)
                .collect(Collectors.groupingBy(classificador, LinkedHashMap::new, Collectors.counting()));
    }

    // Indicador 1: Quantidade de consultas realizadas (concluídas) e total em um determinado período
    public Map<String, Object> consultasNoPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio != null && fim != null && fim.isBefore(inicio)) {
            throw new IllegalArgumentException("A data final não pode ser anterior à data inicial.");
        }

        Predicate<Consulta> dentroDoPeriodo = c ->
                (inicio == null || !c.getData().isBefore(inicio))
                        && (fim == null || !c.getData().isAfter(fim));

        Predicate<Consulta> realizadaNoPeriodo = dentroDoPeriodo
                .and(c -> c.getSituacao() == SituacaoConsulta.CONCLUIDA);

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("dataInicio", inicio);
        resultado.put("dataFim", fim);
        resultado.put("quantidadeConsultasRealizadas", contarConsultas(realizadaNoPeriodo));
        resultado.put("totalConsultasNoPeriodo", contarConsultas(dentroDoPeriodo));
        return resultado;
    }

    // Indicador 2: Quantidade de atendimentos por modalidade (Rotina, Especializada, Emergência, Cirurgia)
    public Map<String, Long> atendimentosPorModalidade() {
        Map<String, Long> contagem = new LinkedHashMap<>();
        contagem.put("ConsultaRotina", 0L);
        contagem.put("ConsultaEspecializada", 0L);
        contagem.put("AtendimentoEmergencia", 0L);
        contagem.put("ProcedimentoCirurgico", 0L);

        Map<String, Long> agrupado = agruparAtendimentos(a -> true, Atendimento::getModalidade);
        contagem.putAll(agrupado);
        return contagem;
    }

    // Indicador 3: Quantidade de quartos disponíveis e ocupados via Predicate<Quarto>
    public Map<String, Long> disponibilidadeQuartos() {
        Predicate<Quarto> disponiveis = Quarto::verificarDisponibilidade;
        Predicate<Quarto> ocupados = q -> q.getSituacaoAtual() == SituacaoQuarto.OCUPADO;
        Predicate<Quarto> manutencao = q -> q.getSituacaoAtual() == SituacaoQuarto.MANUTENCAO;

        Map<String, Long> resultado = new LinkedHashMap<>();
        resultado.put("disponiveis", quartoService.contarQuartos(disponiveis));
        resultado.put("ocupados", quartoService.contarQuartos(ocupados));
        resultado.put("manutencao", quartoService.contarQuartos(manutencao));
        resultado.put("total", quartoService.contarQuartos(q -> true));
        return resultado;
    }

    // Indicador 4: Quantidade de atendimentos por profissional via Function<Atendimento, String>
    public Map<String, Long> atendimentosPorProfissional() {
        Function<Atendimento, String> nomeProfissional = a -> a.getProfissionalResponsavel().getNome();
        return agruparAtendimentos(a -> true, nomeProfissional);
    }

    public Map<String, Object> resumoGerencial(LocalDate inicio, LocalDate fim) {
        Map<String, Object> resumo = new LinkedHashMap<>();
        resumo.put("consultasNoPeriodo", consultasNoPeriodo(inicio, fim));
        resumo.put("atendimentosPorModalidade", atendimentosPorModalidade());
        resumo.put("quartos", disponibilidadeQuartos());
        resumo.put("atendimentosPorProfissional", atendimentosPorProfissional());
        return resumo;
    }
}
