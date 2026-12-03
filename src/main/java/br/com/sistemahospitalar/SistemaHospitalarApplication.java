package br.com.sistemahospitalar;

import br.com.sistemahospitalar.enums.*;
import br.com.sistemahospitalar.model.*;
import br.com.sistemahospitalar.service.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@SpringBootApplication
public class SistemaHospitalarApplication {

    public static void main(String[] args) {
        SpringApplication.run(SistemaHospitalarApplication.class, args);
    }

    // Carga inicial de dados de exemplo no banco H2 para facilitar testes e demonstração
    @Bean
    @Profile("!test")
    CommandLineRunner carregarDadosIniciais(PacienteService pacienteService,
                                            ProfissionalService profissionalService,
                                            QuartoService quartoService,
                                            ConsultaService consultaService,
                                            AtendimentoEmergenciaService emergenciaService,
                                            ProcedimentoCirurgicoService procedimentoService,
                                            InternacaoService internacaoService) {
        return args -> {
            if (!pacienteService.listar().isEmpty()) {
                return;
            }

            Paciente mariana = pacienteService.cadastrar(new Paciente(
                    "Mariana Souza", "123.456.789-00", LocalDate.of(1990, 8, 14),
                    "(31) 98888-1020", "Rua Central, 100 - Belo Horizonte", "mariana@email.com"));
            Paciente joao = pacienteService.cadastrar(new Paciente(
                    "João Ferreira", "987.654.321-00", LocalDate.of(1982, 2, 3),
                    "(31) 97777-2211", "Av. Afonso Pena, 450 - Belo Horizonte", "joao@email.com"));
            Paciente carla = pacienteService.cadastrar(new Paciente(
                    "Carla Mendes", "456.789.123-00", LocalDate.of(1996, 11, 22),
                    "(31) 96666-3344", "Rua da Bahia, 820 - Belo Horizonte", "carla@email.com"));

            ProfissionalSaude draAna = profissionalService.cadastrar(
                    "CLINICO_GERAL", "Dra. Ana Costa", "CRM-54321",
                    "(31) 97777-1188", "ana@hospital.com", null, null, null);
            ProfissionalSaude drLucas = profissionalService.cadastrar(
                    "ESPECIALISTA", "Dr. Lucas Vieira", "CRM-12345",
                    "(31) 98888-0099", "lucas@hospital.com", "Cardiologia", null, null);
            ProfissionalSaude drRafael = profissionalService.cadastrar(
                    "CIRURGIAO", "Dr. Rafael Lima", "CRM-67890",
                    "(31) 99999-4455", "rafael@hospital.com", null,
                    "Cirurgia Geral", "Especialista em procedimentos minimamente invasivos");

            Quarto quarto201 = quartoService.cadastrar(new Quarto(201, 2, 2, TipoQuarto.ENFERMARIA));
            Quarto quarto204 = quartoService.cadastrar(new Quarto(204, 2, 1, TipoQuarto.APARTAMENTO));
            quartoService.cadastrar(new Quarto(305, 3, 1, TipoQuarto.UTI));

            LocalDate hoje = LocalDate.now();

            Consulta c1 = consultaService.agendar(
                    "ROTINA", mariana.getId(), draAna.getId(),
                    hoje.minusDays(2), LocalTime.of(9, 0),
                    "Avaliação clínica anual", null, "Exames de rotina solicitados.");
            consultaService.alterarSituacao(c1.getId(), SituacaoConsulta.CONFIRMADA);
            consultaService.alterarSituacao(c1.getId(), SituacaoConsulta.EM_ATENDIMENTO);
            consultaService.alterarSituacao(c1.getId(), SituacaoConsulta.CONCLUIDA);

            Consulta c2 = consultaService.agendar(
                    "ESPECIALIZADA", joao.getId(), drLucas.getId(),
                    hoje, LocalTime.of(10, 30),
                    "Acompanhamento cardiológico", "Cardiologia", "Trazer eletrocardiograma.");
            consultaService.alterarSituacao(c2.getId(), SituacaoConsulta.CONFIRMADA);

            emergenciaService.registrar(
                    carla.getId(), draAna.getId(), hoje, LocalTime.of(8, 15),
                    PrioridadeEmergencia.CRITICA, "Dor torácica intensa", "Prioridade máxima na triagem.");
            emergenciaService.registrar(
                    mariana.getId(), drLucas.getId(), hoje, LocalTime.of(8, 45),
                    PrioridadeEmergencia.MODERADA, "Febre persistente", "Aguardando avaliação médica.");

            procedimentoService.agendar(
                    joao.getId(), drRafael.getId(), LocalDateTime.of(hoje.plusDays(1), LocalTime.of(8, 0)),
                    "Apendicectomia", "Videolaparoscópica", "Sala 01",
                    "Jejum absoluto de 8 horas", "Paciente orientado.");

            internacaoService.registrar(
                    carla.getId(), draAna.getId(), quarto204.getId(),
                    hoje.minusDays(1), hoje.plusDays(2), "Observação clínica contínua.");

            Internacao intConcluida = internacaoService.registrar(
                    mariana.getId(), drLucas.getId(), quarto201.getId(),
                    hoje.minusDays(7), hoje.minusDays(4), "Internação para exames cardiológicos.");
            internacaoService.registrarAlta(intConcluida.getId());

            pacienteService.adicionarInformacaoHistorico(
                    mariana.getId(), "Paciente apresentou boa evolução clínica na última internação.");
        };
    }
}
