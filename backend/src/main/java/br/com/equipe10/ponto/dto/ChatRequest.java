package br.com.equipe10.ponto.dto;

import jakarta.validation.constraints.NotBlank;

/** conversationId identifica a conversa: mesma id = a assistente lembra do que foi dito. */
public record ChatRequest(
        @NotBlank(message = "O conversationId é obrigatório") String conversationId,
        @NotBlank(message = "A mensagem não pode ser vazia") String mensagem
) {}
