
package com.davidandredaniel.springbootaula01.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO responsável por receber as credenciais de login.
 */
public class LoginRequestDTO {

    @NotBlank(message = "O email é obrigatório.")
    @Email(message = "O email informado não é válido.")
    private String email;

    @NotBlank(message = "A palavra-passe é obrigatória.")
    private String password;

    // Construtor vazio para desserialização do JSON.
    public LoginRequestDTO() {
    }

    // Devolve o email informado.
    public String getEmail() {
        return email;
    }

    // Define o email informado.
    public void setEmail(String email) {
        this.email = email;
    }

    // Devolve a palavra-passe informada.
    public String getPassword() {
        return password;
    }

    // Define a palavra-passe informada.
    public void setPassword(String password) {
        this.password = password;
    }
}
