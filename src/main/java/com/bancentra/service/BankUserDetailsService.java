package com.bancentra.service;

import com.bancentra.entity.BankUser;
import com.bancentra.repository.BankUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Recupera gli utenti bancari per l'autenticazione Spring Security.
 */
@Service
public class BankUserDetailsService implements UserDetailsService {

    private final BankUserRepository bankUserRepository;

    public BankUserDetailsService(BankUserRepository bankUserRepository) {
        this.bankUserRepository = bankUserRepository;
    }

    /**
     * Carica le credenziali di un utente tramite username.
     */
    @Override
    public UserDetails loadUserByUsername(String username) {

        BankUser bankUser = bankUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utente non trovato"));

        return User.withUsername(bankUser.getUsername())
                .password(bankUser.getPasswordHash())
                .roles("USER")
                .build();
    }
}