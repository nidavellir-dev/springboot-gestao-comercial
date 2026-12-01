
package com.davidandredaniel.springbootaula01.dto.auth;

/**
 * DTO responsável por devolver os dados do token JWT.
 */
public class LoginResponseDTO {

    private final String accessToken;
    private final String tokenType;
    private final long expiresIn;

    // Inicializa os dados da resposta de autenticação.
    public LoginResponseDTO(
            String accessToken,
            String tokenType,
            long expiresIn) {

        this.accessToken = accessToken;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
    }

    // Devolve o token de acesso.
    public String getAccessToken() {
        return accessToken;
    }

    // Devolve o tipo de autenticação.
    public String getTokenType() {
        return tokenType;
    }

    // Devolve a validade do token em segundos.
    public long getExpiresIn() {
        return expiresIn;
    }
}
