package com.bancentra.controller;

import com.bancentra.dto.BankUserRequest;
import com.bancentra.dto.LoginRequest;
import com.bancentra.dto.PinRequest;
import com.bancentra.service.AuthService;
import com.bancentra.service.BankUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

/**
 * Espone le API per la registrazione degli utenti Bancentra.
 */
@RestController
@RequestMapping("/api/auth")
public class BankUserController {

    private final BankUserService bankUserService;
    private final AuthService authService;
    private final SecurityContextRepository securityContextRepository;

    public BankUserController(BankUserService bankUserService,
                              AuthService authService,
                              SecurityContextRepository securityContextRepository) {
        this.bankUserService = bankUserService;
        this.authService = authService;
        this.securityContextRepository = securityContextRepository;
    }

    /**
     * Registra un nuovo utente con password protetta tramite BCrypt.
     */
    @PostMapping("/register")
    public ResponseEntity<Long> registerUser(@Valid @RequestBody BankUserRequest request) {
        Long userId = bankUserService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(userId);
    }

    /**
     * Autentica un utente e salva l'autenticazione nella sessione HTTP.
     */
    @PostMapping("/login")
    public ResponseEntity<String> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        Authentication authentication = authService.login(request);
        httpRequest.getSession(true);
        httpRequest.changeSessionId();
        httpRequest.getSession(false).setAttribute("PIN_UNLOCKED", Boolean.FALSE);
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
        securityContextRepository.saveContext(securityContext, httpRequest, httpResponse
        );
        return ResponseEntity.ok("Login effettuato con successo");
    }

    /**
     * Restituisce il token CSRF necessario per le richieste protette.
     */
    @GetMapping("/csrf")
    public CsrfToken getCsrfToken(CsrfToken csrfToken) {
        return csrfToken;
    }

    /**
     * Configura il PIN dell'utente autenticato
     * e sblocca la sessione dopo la prima configurazione.
     */
    @PostMapping("/pin/setup")
    public ResponseEntity<String> setupPin(@Valid @RequestBody PinRequest request, Authentication authentication, HttpServletRequest httpRequest) {
        bankUserService.configurePin(
                authentication.getName(),
                request.pin()
        );
        HttpSession session = httpRequest.getSession(false);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Sessione non disponibile");
        }
        session.setAttribute("PIN_UNLOCKED", Boolean.TRUE);
        return ResponseEntity.ok("PIN configurato e applicazione sbloccata");
    }

    /**
     * Verifica il PIN dell'utente autenticato.
     *
     * La verifica applica il limite dei tentativi falliti
     * e il blocco temporaneo configurato nel servizio.
     */
    @PostMapping("/pin/verify")
    public ResponseEntity<String> verifyPin(@RequestBody PinRequest request, Authentication authentication, HttpServletRequest httpRequest) {
        boolean validPin = bankUserService.verifyPin(authentication.getName(), request.pin());

        if (!validPin) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("PIN non valido o temporaneamente bloccato");
        }
        HttpSession session = httpRequest.getSession(false);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Sessione non disponibile");
        }
        session.setAttribute("PIN_UNLOCKED", Boolean.TRUE);
        return ResponseEntity.ok("Applicazione sbloccata con successo");
    }

    /**
     * Verifica se l'utente autenticato ha già configurato un PIN.
     */
    @GetMapping("/pin/status")
    public ResponseEntity<Boolean> getPinStatus(Authentication authentication) {
        boolean configured = bankUserService.hasConfiguredPin(authentication.getName());
        return ResponseEntity.ok(configured);
    }
}