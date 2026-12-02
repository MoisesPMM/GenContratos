package br.com.contratos.comum.model.repositories;

import br.com.contratos.comum.model.entities.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends BaseRepository <Usuario> {
   Optional<Usuario>  findByEmail(String email);
}
