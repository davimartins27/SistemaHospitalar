package br.com.sistemahospitalar.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "profissionais")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "categoria_profissional")
public abstract class ProfissionalSaude {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome do profissional é obrigatório.")
    @Column(nullable = false)
    private String nome;

    @NotBlank(message = "O registro profissional é obrigatório.")
    @Column(nullable = false, unique = true)
    private String registroProfissional;

    private String telefone;

    @Email(message = "Informe um e-mail válido.")
    private String email;

    @Column(nullable = false)
    private boolean disponivel = true;

    public ProfissionalSaude() {
    }

    public ProfissionalSaude(String nome, String registroProfissional, String telefone, String email) {
        this.nome = nome;
        this.registroProfissional = registroProfissional;
        this.telefone = telefone;
        this.email = email;
        this.disponivel = true;
    }

    // Cada categoria de profissional valida os tipos de atendimento compatíveis com sua atuação
    public abstract void validarAtendimento(Atendimento atendimento);

    public boolean verificarDisponibilidade() {
        return this.disponivel;
    }

    public void atualizarDados(String nome, String telefone, String email, boolean disponivel) {
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
        this.disponivel = disponivel;
    }

    public String getCategoria() {
        return getClass().getSimpleName();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getRegistroProfissional() {
        return registroProfissional;
    }

    public void setRegistroProfissional(String registroProfissional) {
        this.registroProfissional = registroProfissional;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }
}
