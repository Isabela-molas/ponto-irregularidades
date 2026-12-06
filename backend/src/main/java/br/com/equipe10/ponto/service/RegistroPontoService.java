package br.com.equipe10.ponto.service;

import br.com.equipe10.ponto.dto.RegistroPontoRequest;
import br.com.equipe10.ponto.dto.RegistroPontoResponse;
import br.com.equipe10.ponto.exception.RegraNegocioException;
import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.model.Ocorrencia;
import br.com.equipe10.ponto.model.RegistroPonto;
import br.com.equipe10.ponto.model.enums.OrigemBatida;
import br.com.equipe10.ponto.model.enums.OrigemDeteccao;
import br.com.equipe10.ponto.model.enums.StatusRegistro;
import br.com.equipe10.ponto.model.enums.TipoBatida;
import br.com.equipe10.ponto.model.enums.TipoOcorrencia;
import br.com.equipe10.ponto.repository.OcorrenciaRepository;
import br.com.equipe10.ponto.repository.RegistroPontoRepository;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Coração do sistema: registra batidas aplicando as regras de negócio.
 *
 * Regras que BLOQUEIAM (lançam RegraNegocioException -> HTTP 422):
 *   RN02 colaborador inativo não bate ponto
 *   RN03 batida não pode ser no futuro
 *   RN04 sequência de batidas válida no dia
 *   RN05 batida duplicada (menos de 2 minutos da anterior)
 *   RN10 ajuste manual exige justificativa
 *
 * Regras que SINALIZAM (salvam a batida, mas geram uma Ocorrencia):
 *   RN06 intervalo menor que o mínimo (CLT art. 71)  -> implementada como exemplo
 *   TODO (Pessoa 3) RN07 interjornada < 11h (CLT art. 66)
 *   TODO (Pessoa 3) RN08 mais de 2h extras no dia (CLT art. 59)
 *   TODO (Pessoa 3) RN09 atraso acima da tolerância (CLT art. 58 §1º)
 */
@Service
public class RegistroPontoService {

    static final long MINUTOS_DUPLICIDADE = 2;
    static final int INTERVALO_MINIMO_PADRAO = 60;

    private final RegistroPontoRepository registroRepository;
    private final OcorrenciaRepository ocorrenciaRepository;
    private final ColaboradorService colaboradorService;

    public RegistroPontoService(RegistroPontoRepository registroRepository,
                                OcorrenciaRepository ocorrenciaRepository,
                                ColaboradorService colaboradorService) {
        this.registroRepository = registroRepository;
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.colaboradorService = colaboradorService;
    }

    @Transactional
    public RegistroPontoResponse registrar(RegistroPontoRequest req) {
        Colaborador colaborador = colaboradorService.buscarEntidade(req.colaboradorId());
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime dataHora = req.dataHora() != null ? req.dataHora() : agora;
        OrigemBatida origem = req.origem() != null ? req.origem() : OrigemBatida.WEB;

        // RN02
        if (!colaborador.isAtivo()) {
            throw new RegraNegocioException("Colaborador inativo não pode registrar ponto.");
        }
        // RN03
        if (dataHora.isAfter(agora.plusMinutes(1))) {
            throw new RegraNegocioException("Não é permitido registrar batida com data/hora no futuro.");
        }
        // RN10
        if (origem == OrigemBatida.AJUSTE_MANUAL && (req.justificativa() == null || req.justificativa().isBlank())) {
            throw new RegraNegocioException("Ajuste manual de ponto exige uma justificativa.");
        }

        List<RegistroPonto> batidasDoDia = batidasDoDia(colaborador.getId(), dataHora.toLocalDate());
        RegistroPonto ultima = batidasDoDia.isEmpty() ? null : batidasDoDia.getLast();

        if (ultima != null) {
            // RN05
            long minutos = Duration.between(ultima.getDataHora(), dataHora).toMinutes();
            if (Math.abs(minutos) < MINUTOS_DUPLICIDADE) {
                throw new RegraNegocioException("Batida duplicada: já existe um registro há menos de "
                        + MINUTOS_DUPLICIDADE + " minutos.");
            }
            if (dataHora.isBefore(ultima.getDataHora())) {
                throw new RegraNegocioException("A batida não pode ser anterior à última batida do dia ("
                        + ultima.getDataHora().toLocalTime() + ").");
            }
        }
        // RN04
        validarSequencia(ultima, req.tipo());

        RegistroPonto registro = new RegistroPonto();
        registro.setColaborador(colaborador);
        registro.setDataHora(dataHora);
        registro.setTipo(req.tipo());
        registro.setOrigem(origem);
        registro.setJustificativa(req.justificativa());
        registro = registroRepository.save(registro);

        // Regras que sinalizam
        verificarIntervalo(registro, batidasDoDia);
        // TODO (Pessoa 3): verificarInterjornada(registro); verificarHoraExtra(...); verificarAtraso(...)
        // TODO (Pessoa 5): chamar a API de ML e preencher registro.setScoreRisco(...)

        return RegistroPontoResponse.from(registro);
    }

    @Transactional(readOnly = true)
    public List<RegistroPontoResponse> listarDoDia(Long colaboradorId, LocalDate data) {
        colaboradorService.buscarEntidade(colaboradorId);
        return batidasDoDia(colaboradorId, data).stream().map(RegistroPontoResponse::from).toList();
    }

    // ---------------------------------------------------------------- regras

    /** RN04: ENTRADA -> (SAIDA_INTERVALO -> RETORNO_INTERVALO)? -> SAIDA */
    void validarSequencia(RegistroPonto ultima, TipoBatida novo) {
        TipoBatida anterior = ultima == null ? null : ultima.getTipo();
        boolean valido = switch (novo) {
            case ENTRADA -> anterior == null;
            case SAIDA_INTERVALO -> anterior == TipoBatida.ENTRADA;
            case RETORNO_INTERVALO -> anterior == TipoBatida.SAIDA_INTERVALO;
            case SAIDA -> anterior == TipoBatida.ENTRADA || anterior == TipoBatida.RETORNO_INTERVALO;
        };
        if (!valido) {
            String msg = anterior == null
                    ? "A primeira batida do dia deve ser uma ENTRADA."
                    : anterior == TipoBatida.SAIDA
                        ? "A jornada de hoje já foi encerrada com uma SAIDA."
                        : "Sequência inválida: não é possível registrar " + novo + " depois de " + anterior + ".";
            throw new RegraNegocioException(msg);
        }
    }

    /** RN06 (sinaliza): intervalo menor que o mínimo da jornada (padrão 60 min - CLT art. 71). */
    private void verificarIntervalo(RegistroPonto registro, List<RegistroPonto> batidasAnteriores) {
        if (registro.getTipo() != TipoBatida.RETORNO_INTERVALO) return;

        batidasAnteriores.stream()
                .filter(b -> b.getTipo() == TipoBatida.SAIDA_INTERVALO)
                .reduce((a, b) -> b)
                .ifPresent(saida -> {
                    long minutos = Duration.between(saida.getDataHora(), registro.getDataHora()).toMinutes();
                    int minimo = registro.getColaborador().getJornada() != null
                            ? registro.getColaborador().getJornada().getIntervaloMinimoMin()
                            : INTERVALO_MINIMO_PADRAO;
                    if (minutos < minimo) {
                        registro.setStatus(StatusRegistro.SUSPEITO);
                        ocorrenciaRepository.save(new Ocorrencia(registro, TipoOcorrencia.INTERVALO_INSUFICIENTE,
                                OrigemDeteccao.REGRA,
                                "Intervalo de " + minutos + " min, abaixo do mínimo de " + minimo + " min."));
                    }
                });
    }

    private List<RegistroPonto> batidasDoDia(Long colaboradorId, LocalDate data) {
        return registroRepository.findByColaboradorIdAndDataHoraBetweenOrderByDataHoraAsc(
                colaboradorId, data.atStartOfDay(), data.plusDays(1).atStartOfDay().minusNanos(1));
    }
}
