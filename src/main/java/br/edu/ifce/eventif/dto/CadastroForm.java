package br.edu.ifce.eventif.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CadastroForm {

    @NotBlank(message = "Informe o nome")
    @Size(max = 100, message = "Máximo de 100 caracteres")
    private String nome;

    @NotBlank(message = "Informe o email")
    @Email(message = "Email inválido")
    @Size(max = 150, message = "Máximo de 150 caracteres")
    private String email;

    @NotBlank(message = "Informe a senha")
    @Size(min = 6, max = 60, message = "A senha deve ter de 6 a 60 caracteres")
    private String senha;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}
