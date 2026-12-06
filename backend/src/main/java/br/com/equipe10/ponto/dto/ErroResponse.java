package br.com.equipe10.ponto.dto;

import java.time.LocalDateTime;
import java.util.List;

/** Formato padrão de erro devolvido pela API (nada de erro 500 genérico). */
public record ErroResponse(int status, String mensagem, List<String> detalhes, LocalDateTime timestamp) {
    public ErroResponse(int status, String mensagem) {
        this(status, mensagem, List.of(), LocalDateTime.now());
    }
}
