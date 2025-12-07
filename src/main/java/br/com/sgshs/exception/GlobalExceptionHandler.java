package br.com.sgshs.exception;

import br.com.sgshs.exception.dto.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDTO> handleDataIntegrityViolation(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        String msg = (ex.getRootCause() != null)
                ? ex.getRootCause().getMessage()
                : ex.getMessage();

        String normalized = msg.toLowerCase();

        if (normalized.contains("key (cpf)") || normalized.contains("cpf") && normalized.contains("already exists")) {
            ErrorResponseDTO error = ErrorResponseDTO.builder()
                    .error("duplicated_cpf")
                    .message("O CPF informado já está cadastrado.")
                    .status(HttpStatus.BAD_REQUEST.value())
                    .path(request.getRequestURI())
                    .timestamp(LocalDateTime.now())
                    .build();

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }

        ErrorResponseDTO generic = ErrorResponseDTO.builder()
                .error("internal_error")
                .message("Erro inesperado ao processar a requisição.")
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(generic);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request
    ) {
        ErrorResponseDTO err = ErrorResponseDTO.builder()
                .error("invalid_argument")
                .message(ex.getMessage())
                .status(HttpStatus.BAD_REQUEST.value())
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
    }

}




