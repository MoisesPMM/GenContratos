package br.com.contratos.users;

import br.com.contratos.models.UserAccount;
import br.com.contratos.comum.model.services.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {
    private final UserAccountRepository repository = mock(UserAccountRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final UserService service = new UserService(repository, encoder);

    @Test
    void normalizesEmailAndNeverPersistsPlainPassword() {
        when(encoder.encode("senha-de-teste-longa")).thenReturn("hashed-password");
        when(repository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));
        UserAccount user = service.register("  Ana Silva  ", " ANA@EXAMPLE.COM ", "senha-de-teste-longa");
        assertThat(user.getName()).isEqualTo("Ana Silva");
        assertThat(user.getEmail()).isEqualTo("ana@example.com");
        assertThat(user.getPasswordHash()).isEqualTo("hashed-password");
    }

    @Test
    void refusesDuplicateEmailBeforeSaving() {
        when(repository.existsByEmail("ana@example.com")).thenReturn(true);
        assertThatThrownBy(() -> service.register("Ana", "ANA@EXAMPLE.COM", "senha-de-teste-longa"))
            .isInstanceOf(ResponseStatusException.class);
        verify(repository, never()).saveAndFlush(any());
        verifyNoInteractions(encoder);
    }
}
