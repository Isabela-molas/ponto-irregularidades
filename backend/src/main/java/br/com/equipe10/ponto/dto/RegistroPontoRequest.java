package br.com.equipe10.ponto.dto;

import br.com.equipe10.ponto.model.enums.OrigemBatida;
import br.com.equipe10.ponto.model.enums.TipoBatida;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/** Se dataHora vier vazia, usa o horário atual. */
public record RegistroPontoRequest(
        @NotNull(message = "O colaborador é obrigatório") Long colaboradorId,
        @NotNull(message = "O tipo da batida é obrigatório") TipoBatida tipo,
        LocalDateTime dataHora,
        OrigemBatida origem,
        String justificativa
) {}
