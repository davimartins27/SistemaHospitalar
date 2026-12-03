package br.com.sistemahospitalar;

import br.com.sistemahospitalar.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:sistema_hospitalar_seed_test;DB_CLOSE_DELAY=0",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false"
})
class CargaInicialApplicationTest {

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private ProfissionalService profissionalService;

    @Autowired
    private QuartoService quartoService;

    @Autowired
    private IndicadoresService indicadoresService;

    @Test
    void deveCarregarDadosIniciaisNoBancoH2SemErros() {
        assertFalse(pacienteService.listar().isEmpty());
        assertFalse(profissionalService.listar().isEmpty());
        assertFalse(quartoService.listar().isEmpty());
        assertTrue(indicadoresService.atendimentosPorModalidade().get("ConsultaRotina") >= 1L);
        assertTrue(indicadoresService.atendimentosPorModalidade().get("ProcedimentoCirurgico") >= 1L);
    }
}
