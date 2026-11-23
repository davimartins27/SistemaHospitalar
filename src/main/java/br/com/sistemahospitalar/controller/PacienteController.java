package br.com.sistemahospitalar.controller;

import br.com.sistemahospitalar.model.HistoricoMedico;
import br.com.sistemahospitalar.model.Paciente;
import br.com.sistemahospitalar.service.PacienteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pacientes")
public class PacienteController {

    private final PacienteService pacienteService;

    public PacienteController(PacienteService pacienteService) {
        this.pacienteService = pacienteService;
    }

    @GetMapping
    public List<Paciente> listar() {
        return pacienteService.listar();
    }

    @GetMapping("/{id}")
    public Paciente buscar(@PathVariable Long id) {
        return pacienteService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Paciente cadastrar(@Valid @RequestBody Paciente paciente) {
        return pacienteService.cadastrar(paciente);
    }

    @PutMapping("/{id}")
    public Paciente atualizar(@PathVariable Long id, @Valid @RequestBody Paciente paciente) {
        return pacienteService.atualizar(id, paciente);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        pacienteService.excluir(id);
    }

    @GetMapping("/{id}/historico")
    public Map<String, Object> consultarHistorico(@PathVariable Long id) {
        return pacienteService.consultarHistorico(id);
    }

    @PostMapping("/{id}/historico")
    public HistoricoMedico adicionarInformacaoHistorico(@PathVariable Long id,
                                                        @Valid @RequestBody InformacaoHistoricoRequest request) {
        return pacienteService.adicionarInformacaoHistorico(id, request.informacao());
    }

    public record InformacaoHistoricoRequest(@NotBlank String informacao) {
    }
}
