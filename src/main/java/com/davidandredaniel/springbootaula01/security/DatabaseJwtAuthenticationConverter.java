
package com.davidandredaniel.springbootaula01.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Converte um JWT numa autenticação com autoridades actuais da BD.
 */
@Component
public class DatabaseJwtAuthenticationConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UserDetailsService userDetailsService;

    // Inicializa o serviço de consulta dos utilizadores.
    public DatabaseJwtAuthenticationConverter(
            UserDetailsService userDetailsService) {

        this.userDetailsService = userDetailsService;
    }

    /**
     * Recupera o utilizador e as suas autoridades a partir do JWT.
     */
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {

        // Carrega os dados actuais do utilizador.
        UserDetails userDetails =
                userDetailsService.loadUserByUsername(jwt.getSubject());

        // Verifica o estado da conta.
        if (!userDetails.isAccountNonExpired()) {
            throw new AccountExpiredException("A conta do utilizador expirou.");
        }

        if (!userDetails.isAccountNonLocked()) {
            throw new LockedException("A conta do utilizador está bloqueada.");
        }

        if (!userDetails.isCredentialsNonExpired()) {
            throw new CredentialsExpiredException(
                    "As credenciais do utilizador expiraram."
            );
        }

        if (!userDetails.isEnabled()) {
            throw new DisabledException("A conta do utilizador está desactivada.");
        }

        // Cria a autenticação com as autoridades actuais.
        return new UsernamePasswordAuthenticationToken(
                userDetails,
                jwt,
                userDetails.getAuthorities()
        );
    }
}
