package br.com.equipe10.ponto.service;

import br.com.equipe10.ponto.dto.OcorrenciaResponse;
import br.com.equipe10.ponto.exception.RecursoNaoEncontradoException;
import br.com.equipe10.ponto.exception.RegraNegocioException;
import br.com.equipe10.ponto.model.Ocorrencia;
import br.com.equipe10.ponto.repository.OcorrenciaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OcorrenciaService {

    private final OcorrenciaRepository repository;

    public OcorrenciaService(OcorrenciaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<OcorrenciaResponse> listarAbertas(Long colaboradorId) {
        List<Ocorrencia> lista = colaboradorId == null
                ? repository.findByResolvidaFalse()
                : repository.findByRegistroColaboradorIdAndResolvidaFalse(colaboradorId);
        return lista.stream().map(OcorrenciaResponse::from).toList();
    }

    @Transactional
    public OcorrenciaResponse resolver(Long id) {
        Ocorrencia o = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência " + id + " não encontrada."));
        if (o.isResolvida()) {
            throw new RegraNegocioException("Esta ocorrência já foi resolvida.");
        }
        o.setResolvida(true);
        return OcorrenciaResponse.from(o);
    }
}
