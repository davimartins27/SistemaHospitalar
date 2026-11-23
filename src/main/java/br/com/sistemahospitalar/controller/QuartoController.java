package br.com.sistemahospitalar.controller;

import br.com.sistemahospitalar.enums.SituacaoQuarto;
import br.com.sistemahospitalar.enums.TipoQuarto;
import br.com.sistemahospitalar.model.Quarto;
import br.com.sistemahospitalar.service.QuartoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/quartos")
public class QuartoController {

    private final QuartoService quartoService;

    public QuartoController(QuartoService quartoService) {
        this.quartoService = quartoService;
    }

    @GetMapping
    public List<Quarto> listar(@RequestParam(required = false) Boolean disponiveis,
                               @RequestParam(required = false) TipoQuarto tipo) {
        if (Boolean.TRUE.equals(disponiveis)) {
            return quartoService.listarDisponiveis();
        }
        if (tipo != null) {
            return quartoService.listarPorTipo(tipo);
        }
        return quartoService.listar();
    }

    @GetMapping("/{id}")
    public Quarto buscar(@PathVariable Long id) {
        return quartoService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Quarto cadastrar(@Valid @RequestBody Quarto quarto) {
        return quartoService.cadastrar(quarto);
    }

    @PutMapping("/{id}")
    public Quarto atualizar(@PathVariable Long id, @Valid @RequestBody Quarto quarto) {
        return quartoService.atualizar(id, quarto);
    }

    @PutMapping("/{id}/situacao")
    public Quarto alterarSituacao(@PathVariable Long id,
                                  @Valid @RequestBody AlterarSituacaoQuartoRequest request) {
        return quartoService.alterarSituacao(id, request.situacaoAtual());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        quartoService.excluir(id);
    }

    public record AlterarSituacaoQuartoRequest(@NotNull SituacaoQuarto situacaoAtual) {
    }
}
