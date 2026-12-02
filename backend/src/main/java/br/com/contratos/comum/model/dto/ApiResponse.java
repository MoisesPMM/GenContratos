package br.com.contratos.comum.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private T data;
    private Boolean error;
    private String message;
    private List<Map<String, String>> errors;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private HttpStatus status;

    public ApiResponse(T data) {
        this.data = data;
    }

    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<T>(data);
    }

    public static <T> ApiResponse<T> of() {
        return new ApiResponse<T>(null);
    }

    public static ApiResponse<?> error(String message, HttpStatus status) {
        ApiResponse<?> response = new ApiResponse<>(null);
        response.setError(true);
        response.setMessage(message);
        response.setStatus(status == null ? HttpStatus.INTERNAL_SERVER_ERROR : status);
        return response;
    }

    public static ApiResponse<?> error(String message) {
        return ApiResponse.error(message, null);
    }

    public static ApiResponse<?> errors(String message, List<Map<String, String>> errors) {
        ApiResponse<?> response = new ApiResponse<>(null);
        response.setError(true);
        response.setErrors(errors);
        response.setStatus(HttpStatus.BAD_REQUEST);
        response.setMessage(message);
        return response;
    }
}
