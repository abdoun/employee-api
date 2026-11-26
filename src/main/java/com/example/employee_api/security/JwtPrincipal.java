package com.example.employee_api.security;

import org.springframework.security.core.AuthenticatedPrincipal;

import java.io.Serial;
import java.io.Serializable;

/**
 * Stateless principal built from the claims of a verified JWT.
 * There is no local user table - the auth backend is the source of identity.
 */
public record JwtPrincipal(String id, String name, String email)
        implements AuthenticatedPrincipal, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Override
    public String getName() {
        return email;
    }
}
