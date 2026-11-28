
package com.davidandredaniel.springbootaula01.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminBootstrapRequestDTO(

        @NotBlank(message = "O nome é obrigatório.")
        String nome,

        @NotBlank(message = "O email é obrigatório.")
        @Email(message = "O email deve ter um formato válido.")
        String email,

        @NotBlank(message = "A palavra-passe é obrigatória.")
        @Size(
                min = 8,
                message = "A palavra-passe deve ter pelo menos 8 caracteres."
        )
        String password

) {
}

