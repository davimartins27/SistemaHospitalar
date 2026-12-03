package br.com.sistemahospitalar.model;

import br.com.sistemahospitalar.exception.ProfissionalIncompativelException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@DiscriminatorValue("CONSULTA_ROTINA")
public class ConsultaRotina extends Consulta {

    public ConsultaRotina() {
    }

    public ConsultaRotina(LocalDate data, LocalTime horario, Paciente paciente,
                          ProfissionalSaude profissionalResponsavel, String motivo, String observacoes) {
        super(data, horario, paciente, profissionalResponsavel, motivo, observacoes);
    }

    // Regra de negócio: consulta de rotina exige motivo e médico clínico geral responsável
    @Override
    public void validarCondicoesRealizacao() {
        if (getMotivo() == null || getMotivo().isBlank()) {
            throw new IllegalArgumentException("Informe o motivo da consulta de rotina.");
        }
        if (!(getProfissionalResponsavel() instanceof MedicoClinicoGeral)) {
            throw new ProfissionalIncompativelException(
                    "A consulta de rotina deve ser realizada por um médico clínico geral.");
        }
    }
}
