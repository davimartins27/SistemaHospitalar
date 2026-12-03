package br.com.sistemahospitalar.model;

import br.com.sistemahospitalar.exception.ProfissionalIncompativelException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@DiscriminatorValue("CONSULTA_ESPECIALIZADA")
public class ConsultaEspecializada extends Consulta {

    private String especialidade;

    public ConsultaEspecializada() {
    }

    public ConsultaEspecializada(LocalDate data, LocalTime horario, Paciente paciente,
                                 ProfissionalSaude profissionalResponsavel, String especialidade,
                                 String motivo, String observacoes) {
        super(data, horario, paciente, profissionalResponsavel, motivo, observacoes);
        this.especialidade = especialidade;
    }

    // Regra de negócio: consulta especializada exige médico especialista com área compatível
    @Override
    public void validarCondicoesRealizacao() {
        if (especialidade == null || especialidade.isBlank()) {
            throw new IllegalArgumentException("Informe a especialidade da consulta especializada.");
        }
        if (getMotivo() == null || getMotivo().isBlank()) {
            throw new IllegalArgumentException("Informe o motivo da consulta especializada.");
        }
        if (!(getProfissionalResponsavel() instanceof MedicoEspecialista especialista)) {
            throw new ProfissionalIncompativelException(
                    "A consulta especializada deve estar associada a um médico especialista.");
        }
        if (!especialista.atuaNaEspecialidade(especialidade)) {
            throw new ProfissionalIncompativelException(
                    "A especialidade do profissional (" + especialista.getEspecialidade()
                            + ") não é compatível com a especialidade solicitada (" + especialidade + ").");
        }
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }
}
