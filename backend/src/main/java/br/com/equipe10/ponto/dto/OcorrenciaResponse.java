package br.com.equipe10.ponto.dto;

import br.com.equipe10.ponto.model.Ocorrencia;
import br.com.equipe10.ponto.model.enums.OrigemDeteccao;
import br.com.equipe10.ponto.model.enums.TipoOcorrencia;
import java.time.LocalDateTime;

public record OcorrenciaResponse(Long id, Long registroId, Long colaboradorId, String colaboradorNome,
                                 TipoOcorrencia tipo, OrigemDeteccao origemDeteccao, String descricao,
                                 LocalDateTime criadaEm, boolean resolvida) {

    public static OcorrenciaResponse from(Ocorrencia o) {
        var c = o.getRegistro().getColaborador();
        return new OcorrenciaResponse(o.getId(), o.getRegistro().getId(), c.getId(), c.getNome(),
                o.getTipo(), o.getOrigemDeteccao(), o.getDescricao(), o.getCriadaEm(), o.isResolvida());
    }
}
