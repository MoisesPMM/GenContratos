package br.com.contratos.comum.model.repositories;

import br.com.contratos.comum.model.entities.SessaoUsuario;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.Optional;

public interface SessaoUsuarioRepository extends BaseRepository<SessaoUsuario> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SessaoUsuario s where s.hashRenovacao = :hash")
    Optional<SessaoUsuario> buscarParaRenovar(@Param("hash") String hash);

    boolean existsByIdAndUsuarioIdUsuarioAndRevogadaFalseAndExpiraEmAfter(Long id, Long usuario, Instant agora);
}
