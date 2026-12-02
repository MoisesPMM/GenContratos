package br.com.contratos.comum.config;
import br.com.contratos.comum.exceptions.GenericException;
import br.com.contratos.comum.model.dto.ApiResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(GenericException.class)
    ResponseEntity<ApiResponse<?>> negocio(GenericException e) {
        HttpStatus status = e.getStatus() == null ? HttpStatus.INTERNAL_SERVER_ERROR : e.getStatus();
        return erro(status, e.getMessage());
    }
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ApiResponse<?>> credenciais() { return erro(HttpStatus.UNAUTHORIZED, "E-mail ou senha incorretos."); }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiResponse<?>> conflito() { return erro(HttpStatus.CONFLICT, "Não foi possível concluir o cadastro."); }
    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ResponseEntity<ApiResponse<?>> entrada() {
        return erro(HttpStatus.BAD_REQUEST, "Confira os campos. A senha deve ter entre 12 e 72 caracteres, até 72 bytes UTF-8.");
    }
    private ResponseEntity<ApiResponse<?>> erro(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(ApiResponse.error(mensagem, status));
    }
}
