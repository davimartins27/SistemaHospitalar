package br.com.sistemahospitalar.model;

import br.com.sistemahospitalar.exception.ProfissionalIncompativelException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ESPECIALISTA")
public class MedicoEspecialista extends ProfissionalSaude {

    private String especialidade;

    public MedicoEspecialista() {
    }

    public MedicoEspecialista(String nome, String registroProfissional, String telefone, String email, String especialidade) {
        super(nome, registroProfissional, telefone, email);
        this.especialidade = especialidade;
    }

    public boolean atuaNaEspecialidade(String especialidadeSolicitada) {
        return this.especialidade != null
                && especialidadeSolicitada != null
                && this.especialidade.trim().equalsIgnoreCase(especialidadeSolicitada.trim());
    }

    // Regra de negócio: especialista realiza consultas compatíveis com sua área ou emergências
    @Override
    public void validarAtendimento(Atendimento atendimento) {
        if (atendimento instanceof ConsultaEspecializada consultaEspecializada) {
            if (!atuaNaEspecialidade(consultaEspecializada.getEspecialidade())) {
                throw new ProfissionalIncompativelException(
                        "A especialidade do médico (" + especialidade + ") não é compatível com o atendimento solicitado ("
                                + consultaEspecializada.getEspecialidade() + ").");
            }
            return;
        }

        if (atendimento instanceof AtendimentoEmergencia) {
            return;
        }

        throw new ProfissionalIncompativelException(
                "Médico especialista só pode realizar consultas da sua especialidade ou atendimentos de emergência.");
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }
}
