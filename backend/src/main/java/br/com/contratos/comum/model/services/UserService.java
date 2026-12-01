package br.com.contratos.comum.model.services;

import br.com.contratos.comum.model.dto.CadastroDTO;
import br.com.contratos.comum.model.repositories.UserRepository;
import br.com.contratos.comum.model.entities.Usuario;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Locale;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public static String normalizeEmail(String email) { return email.strip().toLowerCase(Locale.ROOT); }

    @Transactional
    public Usuario register(CadastroDTO usuario) {
        String normalized = normalizeEmail(email);
        if (name.strip().length() < 2) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um nome válido.");
        if (userRepository.existsByEmail(normalized)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Não foi possível cadastrar este e-mail.");
        return userRepository.saveAndFlush(new UserAccount(name.strip(), normalized, encoder.encode(password)));
    }

    @Transactional(readOnly = true)
    public Usuario findByEmail(String email) {
        return userRepository.findByEmail(normalizeEmail(email))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Entre na sua conta para continuar."));
    }
}
