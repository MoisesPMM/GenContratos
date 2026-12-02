package br.com.contratos.comum;
import br.com.contratos.comum.exceptions.GenericException;
import br.com.contratos.comum.model.dto.CadastroDTO;
import br.com.contratos.comum.model.entities.Usuario;
import br.com.contratos.comum.model.repositories.UsuarioRepository;
import br.com.contratos.comum.model.services.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class UsuarioServiceTest {
    private final UsuarioRepository repository = mock(UsuarioRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final UsuarioService service = new UsuarioService(repository, encoder);
    private CadastroDTO cadastro(String senha) {
        CadastroDTO dto = new CadastroDTO(); dto.setNome("  Ana Silva  "); dto.setEmail(" ANA@EXAMPLE.TEST ");
        dto.setSenha(senha.toCharArray()); dto.setConfirmacaoSenha(senha.toCharArray()); return dto;
    }
    @Test void normalizarEmailEArmazenarSomenteHash() {
        when(encoder.encode("senha-de-teste-longa")).thenReturn("hashed-password");
        when(repository.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        var dto = cadastro("senha-de-teste-longa");
        Usuario usuario = service.registrar(dto);
        assertThat(usuario.getNome()).isEqualTo("Ana Silva");
        assertThat(usuario.getEmail()).isEqualTo("ana@example.test");
        assertThat(usuario.getSenha()).isEqualTo("hashed-password");
        assertThat(dto.getSenha()).containsOnly('\0');
    }
    @Test void rejeitarSenhaMultibyteQueExcedeLimiteDoBcrypt() {
        assertThatThrownBy(() -> service.registrar(cadastro("á".repeat(40)))).isInstanceOf(GenericException.class);
        verify(repository, never()).saveAndFlush(any());
        verifyNoInteractions(encoder);
    }
    @Test void igualdadeDeEntidadesNovasNaoConfundeUsuarios() {
        Usuario a = new Usuario(); Usuario b = new Usuario();
        assertThat(a).isEqualTo(a).isNotEqualTo(b);
        int hash = a.hashCode(); a.setIdUsuario(1L); b.setIdUsuario(1L);
        assertThat(a).isEqualTo(b); assertThat(a.hashCode()).isEqualTo(hash).isEqualTo(b.hashCode());
    }
}
