package br.com.sistemahospitalar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SistemaHospitalarApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveExecutarFluxoCompletoDaApiComRegrasDeNegocioEIndicadores() throws Exception {
        // 1. Cadastrar dois pacientes
        mockMvc.perform(post("/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Mariana Souza",
                                  "cpf": "123.456.789-00",
                                  "dataNascimento": "1995-05-10",
                                  "telefone": "31999990000",
                                  "endereco": "Rua Central, 100",
                                  "email": "mariana@email.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(post("/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "João Ferreira",
                                  "cpf": "987.654.321-00",
                                  "dataNascimento": "1985-04-12",
                                  "telefone": "31999991111",
                                  "endereco": "Rua B, 200",
                                  "email": "joao@email.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));

        // 2. Cadastrar clínico geral, especialista e cirurgião
        mockMvc.perform(post("/profissionais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoria": "CLINICO_GERAL",
                                  "nome": "Dr. Lucas Vieira",
                                  "registroProfissional": "CRM1001",
                                  "telefone": "31988881111",
                                  "email": "lucas@hospital.com"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/profissionais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoria": "ESPECIALISTA",
                                  "nome": "Dra. Ana Costa",
                                  "registroProfissional": "CRM1002",
                                  "telefone": "31988882222",
                                  "email": "ana@hospital.com",
                                  "especialidade": "Cardiologia"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/profissionais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoria": "CIRURGIAO",
                                  "nome": "Dr. Rafael Lima",
                                  "registroProfissional": "CRM1003",
                                  "telefone": "31988883333",
                                  "email": "rafael@hospital.com",
                                  "areaAtuacaoCirurgica": "Cirurgia Geral",
                                  "informacoesAtuacaoCirurgica": "Videolaparoscopia"
                                }
                                """))
                .andExpect(status().isCreated());

        // 3. Buscar especialista por especialidade
        mockMvc.perform(get("/profissionais/especialidade/Cardiologia"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Dra. Ana Costa"));

        // 4. Profissional incompatível deve retornar 400
        mockMvc.perform(post("/consultas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "modalidade": "ESPECIALIZADA",
                                  "pacienteId": 1,
                                  "profissionalId": 2,
                                  "data": "2026-12-01",
                                  "horario": "09:00:00",
                                  "motivo": "Enxaqueca",
                                  "especialidade": "Neurologia"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());

        // 5. Agendar consulta especializada válida e testar conflito de horário (HTTP 409)
        mockMvc.perform(post("/consultas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "modalidade": "ESPECIALIZADA",
                                  "pacienteId": 1,
                                  "profissionalId": 2,
                                  "data": "2026-12-01",
                                  "horario": "09:00:00",
                                  "motivo": "Avaliação cardiológica",
                                  "especialidade": "Cardiologia"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.situacao").value("AGENDADA"));

        mockMvc.perform(post("/consultas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "modalidade": "ESPECIALIZADA",
                                  "pacienteId": 2,
                                  "profissionalId": 2,
                                  "data": "2026-12-01",
                                  "horario": "09:00:00",
                                  "motivo": "Outro paciente mesmo horário",
                                  "especialidade": "Cardiologia"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").exists());

        // Fluxo válido de situação até CONCLUIDA
        mockMvc.perform(put("/consultas/1/situacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"situacao\": \"CONFIRMADA\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(put("/consultas/1/situacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"situacao\": \"EM_ATENDIMENTO\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(put("/consultas/1/situacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"situacao\": \"CONCLUIDA\"}"))
                .andExpect(status().isOk());

        // 6. Agendar cirurgia com salaCirurgica e validar reserva de sala
        mockMvc.perform(post("/procedimentos-cirurgicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pacienteId": 1,
                                  "cirurgiaoId": 3,
                                  "dataHoraPrevista": "2026-12-05T08:00:00",
                                  "descricao": "Apendicectomia",
                                  "tipoCirurgia": "Eletiva",
                                  "salaCirurgica": "Sala 01",
                                  "observacoesPreOperatorias": "Jejum de 8h"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.salaCirurgica").value("Sala 01"));

        mockMvc.perform(put("/procedimentos-cirurgicos/2/concluir"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/procedimentos-cirurgicos/2/iniciar"))
                .andExpect(status().isOk());
        mockMvc.perform(put("/procedimentos-cirurgicos/2/concluir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"observacoesPosOperatorias\": \"Sucesso\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONCLUIDO"));

        // 7. Quarto, internação, quarto sem vagas (HTTP 409) e alta
        mockMvc.perform(post("/quartos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "numeroIdentificacao": 201,
                                  "andar": 2,
                                  "capacidadeMaxima": 1,
                                  "tipoQuarto": "APARTAMENTO"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/internacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pacienteId": 1,
                                  "profissionalId": 1,
                                  "quartoId": 1,
                                  "dataEntrada": "2026-12-05",
                                  "dataPrevistaAlta": "2026-12-07",
                                  "observacoes": "Recuperação cirúrgica"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quarto.situacaoAtual").value("OCUPADO"));

        mockMvc.perform(post("/internacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pacienteId": 2,
                                  "profissionalId": 1,
                                  "quartoId": 1,
                                  "dataEntrada": "2026-12-05"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").exists());

        mockMvc.perform(post("/internacoes/1/alta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("ALTA"))
                .andExpect(jsonPath("$.quarto.situacaoAtual").value("DISPONIVEL"));

        // 8. Validar endpoints de indicadores gerenciais e filtros
        mockMvc.perform(get("/indicadores/resumo?inicio=2026-12-01&fim=2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.consultasNoPeriodo.quantidadeConsultasRealizadas").value(1))
                .andExpect(jsonPath("$.atendimentosPorModalidade.ConsultaEspecializada").value(1))
                .andExpect(jsonPath("$.atendimentosPorModalidade.ProcedimentoCirurgico").value(1))
                .andExpect(jsonPath("$.quartos.disponiveis").value(1));

        // 9. Verificar páginas estáticas servidas pelo Spring Boot
        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk());
    }
}
