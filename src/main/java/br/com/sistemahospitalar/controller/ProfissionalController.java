package br.com.sistemahospitalar.controller;

import br.com.sistemahospitalar.model.Cirurgiao;
import br.com.sistemahospitalar.model.MedicoClinicoGeral;
import br.com.sistemahospitalar.model.MedicoEspecialista;
import br.com.sistemahospitalar.model.ProfissionalSaude;
import br.com.sistemahospitalar.service.ProfissionalService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/profissionais")
public class ProfissionalController {

    private final ProfissionalService profissionalService;

    public ProfissionalController(ProfissionalService profissionalService) {
        this.profissionalService = profissionalService;
    }

    @GetMapping
    public List<? extends ProfissionalSaude> listar(
            @RequestParam(required = false) String especialidade,
            @RequestParam(defaultValue = "true") boolean somenteDisponiveis) {
        if (especialidade != null && !especialidade.isBlank()) {
            return profissionalService.listarPorEspecialidade(especialidade, somenteDisponiveis);
        }
        return profissionalService.listar();
    }

    @GetMapping("/{id}")
    public ProfissionalSaude buscar(@PathVariable Long id) {
        return profissionalService.buscar(id);
    }

    @GetMapping("/especialidade/{especialidade}")
    public List<MedicoEspecialista> listarPorEspecialidade(
            @PathVariable String especialidade,
            @RequestParam(defaultValue = "true") boolean somenteDisponiveis) {
        return profissionalService.listarPorEspecialidade(especialidade, somenteDisponiveis);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProfissionalSaude cadastrar(@Valid @RequestBody CadastroProfissionalRequest request) {
        return profissionalService.cadastrar(
                request.categoria(),
                request.nome(),
                request.registroProfissional(),
                request.telefone(),
                request.email(),
                request.especialidade(),
                request.areaAtuacaoCirurgica(),
                request.informacoesAtuacaoCirurgica()
        );
    }

    @PutMapping("/{id}")
    public ProfissionalSaude atualizar(@PathVariable Long id,
                                       @Valid @RequestBody AtualizacaoProfissionalRequest request) {
        return profissionalService.atualizar(
                id,
                request.nome(),
                request.telefone(),
                request.email(),
                request.disponivel(),
                request.especialidade(),
                request.areaAtuacaoCirurgica(),
                request.informacoesAtuacaoCirurgica()
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        profissionalService.excluir(id);
    }

    @PostMapping("/{id}/encaminhamentos")
    public MedicoClinicoGeral registrarEncaminhamento(@PathVariable Long id,
                                                      @Valid @RequestBody EncaminhamentoRequest request) {
        return profissionalService.registrarEncaminhamento(
                id,
                request.pacienteId(),
                request.especialidadeDestino(),
                request.motivo()
        );
    }

    @PostMapping("/{id}/procedimentos-realizados")
    public Cirurgiao registrarProcedimentoRealizado(@PathVariable Long id,
                                                    @Valid @RequestBody ProcedimentoRealizadoRequest request) {
        return profissionalService.registrarProcedimentoRealizado(
                id,
                request.pacienteId(),
                request.data(),
                request.descricao()
        );
    }

    public record CadastroProfissionalRequest(
            @NotBlank String categoria,
            @NotBlank String nome,
            @NotBlank String registroProfissional,
            String telefone,
            @Email String email,
            String especialidade,
            String areaAtuacaoCirurgica,
            String informacoesAtuacaoCirurgica
    ) {
    }

    public record AtualizacaoProfissionalRequest(
            @NotBlank String nome,
            String telefone,
            @Email String email,
            Boolean disponivel,
            String especialidade,
            String areaAtuacaoCirurgica,
            String informacoesAtuacaoCirurgica
    ) {
    }

    public record EncaminhamentoRequest(
            @NotNull Long pacienteId,
            @NotBlank String especialidadeDestino,
            @NotBlank String motivo
    ) {
    }

    public record ProcedimentoRealizadoRequest(
            @NotNull Long pacienteId,
            LocalDate data,
            @NotBlank String descricao
    ) {
    }
}
