
package com.davidandredaniel.springbootaula01.service;

import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Serviço responsável pela geração de tokens JWT.
 * <p>
 * Recebe o email de um utilizador autenticado, constrói as informações
 * do token e utiliza o JwtEncoder para assinar digitalmente o JWT.
 * <p>
 * Não é responsável por autenticar credenciais nem validar permissões.
 */
@Service
public class JwtService {

    // Componente responsável por assinar e codificar os tokens JWT.
    private final JwtEncoder jwtEncoder;

    // Identificador da aplicação que emite o token.
    private final String jwtIssuer;

    // Duração de validade de cada token de acesso.
    private final Duration accessTokenExpiration;

    /**
     * Construtor responsável por receber as dependências e configurações
     * necessárias para a geração dos tokens JWT.
     *
     * @param jwtEncoder            componente que assina os tokens
     * @param jwtIssuer             identificador da aplicação emissora
     * @param accessTokenExpiration duração de validade do token
     */
    public JwtService(
            JwtEncoder jwtEncoder,
            @Value("${app.jwt.issuer}") String jwtIssuer,
            @Value("${app.jwt.access-token-expiration}") Duration accessTokenExpiration) {

        this.jwtEncoder = jwtEncoder;
        this.jwtIssuer = jwtIssuer;
        this.accessTokenExpiration = accessTokenExpiration;
    }

    /**
     * Gera um token JWT de acesso para um utilizador autenticado.
     * <p>
     * O email é utilizado como identificador do utilizador (subject).
     * O token recebe a data de emissão, a data de expiração e o emissor.
     * Finalmente, o JwtEncoder assina o token utilizando o algoritmo HS256.
     *
     * @param email email do utilizador autenticado
     * @return token JWT assinado, no formato String
     * @throws IllegalArgumentException quando o email é nulo ou vazio
     */
    public String gerarAccessToken(String email) {

        // Verifica se o email foi informado.
        if (!StringUtils.hasText(email)) {
            throw new IllegalArgumentException(
                    "O email do utilizador é obrigatório para gerar o token."
            );
        }

        // Obtém o instante actual para definir a emissão e a expiração.
        Instant agora = Instant.now();

        // Calcula o momento em que o token deixará de ser válido.
        Instant expiracao = agora.plus(accessTokenExpiration);

        // Constrói as informações (claims) que serão incluídas no JWT.
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtIssuer)
                .subject(email)
                .issuedAt(agora)
                .expiresAt(expiracao)
                .build();

        // Define o cabeçalho do token e o algoritmo de assinatura HS256.
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256)
                .build();

        // Codifica e assina o token, devolvendo o seu valor final.
        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}
