package br.com.sgshs.exception.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ErrorResponseDTO {
    private String error;
    private String message;
    private Integer status;
    private String path;
    private LocalDateTime timestamp;
}

