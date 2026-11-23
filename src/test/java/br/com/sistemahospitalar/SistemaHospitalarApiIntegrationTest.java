package br.com.sistemahospitalar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SistemaHospitalarApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveExecutarFluxoCompletoDaApiComRegrasDeNegocio() throws Exception {
        // 1. Cadastrar paciente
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
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoria").value("MedicoClinicoGeral"));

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
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.especialidade").value("Cardiologia"));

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
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.areaAtuacaoCirurgica").value("Cirurgia Geral"));

        // 3. Buscar especialista por especialidade
        mockMvc.perform(get("/profissionais/especialidade/Cardiologia"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Dra. Ana Costa"));

        // 4. Agendar consulta especializada e validar transição de estados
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

        // Transição inválida (AGENDADA -> CONCLUIDA direto) deve falhar com 400
        mockMvc.perform(put("/consultas/1/situacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"situacao\": \"CONCLUIDA\"}"))
                .andExpect(status().isBadRequest());

        // Fluxo válido: AGENDADA -> CONFIRMADA -> EM_ATENDIMENTO -> CONCLUIDA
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
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("CONCLUIDA"));

        // 5. Agendar procedimento cirúrgico e validar regra de não concluir antes de iniciar
        mockMvc.perform(post("/procedimentos-cirurgicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pacienteId": 1,
                                  "cirurgiaoId": 3,
                                  "dataHoraPrevista": "2026-12-05T08:00:00",
                                  "descricao": "Apendicectomia",
                                  "tipoCirurgia": "Eletiva",
                                  "observacoesPreOperatorias": "Jejum de 8h"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("AGENDADO"));

        mockMvc.perform(put("/procedimentos-cirurgicos/2/concluir"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/procedimentos-cirurgicos/2/iniciar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EM_ANDAMENTO"));

        mockMvc.perform(put("/procedimentos-cirurgicos/2/concluir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"observacoesPosOperatorias\": \"Sucesso\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONCLUIDO"));

        // 6. Cadastrar quarto e internação + registrar alta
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
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.situacaoAtual").value("DISPONIVEL"));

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

        mockMvc.perform(post("/internacoes/1/alta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("ALTA"))
                .andExpect(jsonPath("$.quarto.situacaoAtual").value("DISPONIVEL"));

        // 7. Verificar página estática da Sprint 1 servida pelo Spring Boot
        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk());
    }
}
