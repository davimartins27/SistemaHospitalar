package br.com.sistemahospitalar.model;

import br.com.sistemahospitalar.exception.ProfissionalIncompativelException;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("CIRURGIAO")
public class Cirurgiao extends ProfissionalSaude {

    private String areaAtuacaoCirurgica;

    @Column(length = 1000)
    private String informacoesAtuacaoCirurgica;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "procedimentos_realizados_cirurgiao", joinColumns = @JoinColumn(name = "cirurgiao_id"))
    @Column(name = "registro_procedimento", length = 600)
    private List<String> procedimentosRealizados = new ArrayList<>();

    public Cirurgiao() {
    }

    public Cirurgiao(String nome, String registroProfissional, String telefone, String email,
                     String areaAtuacaoCirurgica, String informacoesAtuacaoCirurgica) {
        super(nome, registroProfissional, telefone, email);
        this.areaAtuacaoCirurgica = areaAtuacaoCirurgica;
        this.informacoesAtuacaoCirurgica = informacoesAtuacaoCirurgica;
    }

    // Regra de negócio: cirurgião é responsável por procedimentos cirúrgicos
    @Override
    public void validarAtendimento(Atendimento atendimento) {
        if (!(atendimento instanceof ProcedimentoCirurgico)) {
            throw new ProfissionalIncompativelException("Cirurgião deve estar associado a um procedimento cirúrgico.");
        }
    }

    // Registra um procedimento realizado pelo cirurgião contendo data, paciente e descrição
    public String registrarProcedimentoRealizado(LocalDate data, Paciente paciente, String descricaoProcedimento) {
        if (data == null || paciente == null || descricaoProcedimento == null || descricaoProcedimento.isBlank()) {
            throw new IllegalArgumentException("Informe data, paciente e descrição para registrar o procedimento realizado.");
        }

        String registro = data + " | Paciente: " + paciente.getNome()
                + " | Procedimento: " + descricaoProcedimento.trim();
        this.procedimentosRealizados.add(registro);
        return registro;
    }

    public String getAreaAtuacaoCirurgica() {
        return areaAtuacaoCirurgica;
    }

    public void setAreaAtuacaoCirurgica(String areaAtuacaoCirurgica) {
        this.areaAtuacaoCirurgica = areaAtuacaoCirurgica;
    }

    public String getInformacoesAtuacaoCirurgica() {
        return informacoesAtuacaoCirurgica;
    }

    public void setInformacoesAtuacaoCirurgica(String informacoesAtuacaoCirurgica) {
        this.informacoesAtuacaoCirurgica = informacoesAtuacaoCirurgica;
    }

    public List<String> getProcedimentosRealizados() {
        return procedimentosRealizados;
    }

    public void setProcedimentosRealizados(List<String> procedimentosRealizados) {
        this.procedimentosRealizados = procedimentosRealizados != null ? procedimentosRealizados : new ArrayList<>();
    }
}
