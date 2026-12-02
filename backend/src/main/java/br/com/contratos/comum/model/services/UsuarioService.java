package br.com.contratos.comum.model.services;

import br.com.contratos.comum.exceptions.GenericException;
import br.com.contratos.comum.model.dto.CadastroDTO;
import br.com.contratos.comum.model.entities.Usuario;
import br.com.contratos.comum.model.repositories.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UsuarioService implements UserDetailsService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public static String normalizarEmail(String email) { return email.strip().toLowerCase(Locale.ROOT); }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        Usuario usuario = usuarioRepository.findByEmail(normalizarEmail(email))
            .orElseThrow(() -> new UsernameNotFoundException("Credenciais inválidas."));
        return org.springframework.security.core.userdetails.User.withUsername(usuario.getEmail())
            .password(usuario.getSenha()).roles("USUARIO").build();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(normalizarEmail(email))
            .orElseThrow(() -> new GenericException("Credenciais inválidas.", HttpStatus.UNAUTHORIZED));
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
            .orElseThrow(() -> new GenericException("Sessão inválida.", HttpStatus.UNAUTHORIZED));
    }

    @Transactional
    public Usuario registrar(CadastroDTO dto) {
        try {
            if (!Arrays.equals(dto.getSenha(), dto.getConfirmacaoSenha()))
                throw new GenericException("As senhas não conferem.", HttpStatus.BAD_REQUEST);
            String senha = new String(dto.getSenha());
            if (senha.isBlank() || senha.getBytes(StandardCharsets.UTF_8).length > 72)
                throw new GenericException("A senha deve ter até 72 bytes em UTF-8 e não pode ser vazia.", HttpStatus.BAD_REQUEST);
            if (dto.getNome().strip().length() < 2)
                throw new GenericException("Informe um nome válido.", HttpStatus.BAD_REQUEST);
            String email = normalizarEmail(dto.getEmail());
            if (usuarioRepository.findByEmail(email).isPresent())
                throw new GenericException("Não foi possível cadastrar este e-mail.", HttpStatus.CONFLICT);
            Usuario usuario = new Usuario();
            usuario.setNome(dto.getNome().strip());
            usuario.setEmail(email);
            usuario.setSenha(passwordEncoder.encode(senha));
            return usuarioRepository.saveAndFlush(usuario);
        } finally {
            if (dto.getSenha() != null) Arrays.fill(dto.getSenha(), '\0');
            if (dto.getConfirmacaoSenha() != null) Arrays.fill(dto.getConfirmacaoSenha(), '\0');
        }
    }
}
