package br.com.equipe10.ponto.dto;

import br.com.equipe10.ponto.model.RegistroPonto;
import br.com.equipe10.ponto.model.enums.OrigemBatida;
import br.com.equipe10.ponto.model.enums.StatusRegistro;
import br.com.equipe10.ponto.model.enums.TipoBatida;
import java.time.LocalDateTime;

public record RegistroPontoResponse(Long id, Long colaboradorId, String colaboradorNome,
                                    LocalDateTime dataHora, TipoBatida tipo, OrigemBatida origem,
                                    StatusRegistro status, Double scoreRisco) {

    public static RegistroPontoResponse from(RegistroPonto r) {
        return new RegistroPontoResponse(r.getId(), r.getColaborador().getId(), r.getColaborador().getNome(),
                r.getDataHora(), r.getTipo(), r.getOrigem(), r.getStatus(), r.getScoreRisco());
    }
}
