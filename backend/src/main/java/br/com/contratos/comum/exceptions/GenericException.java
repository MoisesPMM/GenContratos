package br.com.contratos.comum.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
public class GenericException extends RuntimeException {
    private String message;
    private HttpStatus status;
}
