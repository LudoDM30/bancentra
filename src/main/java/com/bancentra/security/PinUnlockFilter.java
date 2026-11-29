package com.bancentra.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Impedisce l'accesso alle API bancarie quando
 * la sessione non è stata sbloccata tramite PIN.
 */
public class PinUnlockFilter extends OncePerRequestFilter {

    /**
     * Controlla che l'utente sia autenticato e che
     * la sessione HTTP sia stata sbloccata tramite PIN.

     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain
    ) throws ServletException, IOException {
        String path = request.getServletPath();
        if (!path.startsWith("/api/") || path.startsWith("/api/auth/")) {
            filterChain.doFilter(request, response);
            return;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Autenticazione richiesta"
            );
            return;
        }
        HttpSession session = request.getSession(false);
        if (session == null || !Boolean.TRUE.equals(session.getAttribute("PIN_UNLOCKED"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Applicazione bloccata. Inserire il PIN."
            );
            return;
        }
        filterChain.doFilter(request, response);
    }
}