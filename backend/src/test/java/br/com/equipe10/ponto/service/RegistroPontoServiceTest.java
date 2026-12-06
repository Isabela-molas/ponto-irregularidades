package br.com.equipe10.ponto.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.equipe10.ponto.dto.RegistroPontoRequest;
import br.com.equipe10.ponto.dto.RegistroPontoResponse;
import br.com.equipe10.ponto.exception.RegraNegocioException;
import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.model.Ocorrencia;
import br.com.equipe10.ponto.model.RegistroPonto;
import br.com.equipe10.ponto.model.enums.OrigemBatida;
import br.com.equipe10.ponto.model.enums.StatusRegistro;
import br.com.equipe10.ponto.model.enums.TipoBatida;
import br.com.equipe10.ponto.repository.OcorrenciaRepository;
import br.com.equipe10.ponto.repository.RegistroPontoRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Testes unitários das regras de negócio (modelo para as outras services). */
@ExtendWith(MockitoExtension.class)
class RegistroPontoServiceTest {

    @Mock RegistroPontoRepository registroRepository;
    @Mock OcorrenciaRepository ocorrenciaRepository;
    @Mock ColaboradorService colaboradorService;
    @InjectMocks RegistroPontoService service;

    Colaborador ana;
    LocalDateTime ontem8h = LocalDateTime.now().minusDays(1).withHour(8).withMinute(0).withSecond(0).withNano(0);

    @BeforeEach
    void setUp() {
        ana = new Colaborador();
        ana.setId(1L);
        ana.setNome("Ana");
        ana.setAtivo(true);
        when(colaboradorService.buscarEntidade(1L)).thenReturn(ana);
    }

    private RegistroPonto batida(TipoBatida tipo, LocalDateTime quando) {
        RegistroPonto r = new RegistroPonto();
        r.setColaborador(ana);
        r.setTipo(tipo);
        r.setDataHora(quando);
        return r;
    }

    private void batidasExistentes(RegistroPonto... batidas) {
        when(registroRepository.findByColaboradorIdAndDataHoraBetweenOrderByDataHoraAsc(anyLong(), any(), any()))
                .thenReturn(List.of(batidas));
    }

    @Test
    void registraPrimeiraEntradaDoDia() {
        batidasExistentes();
        when(registroRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RegistroPontoResponse resp = service.registrar(new RegistroPontoRequest(1L, TipoBatida.ENTRADA, ontem8h, null, null));

        assertThat(resp.tipo()).isEqualTo(TipoBatida.ENTRADA);
        assertThat(resp.status()).isEqualTo(StatusRegistro.NORMAL);
    }

    @Test
    void rn02_colaboradorInativoNaoBatePonto() {
        ana.setAtivo(false);
        assertThatThrownBy(() -> service.registrar(new RegistroPontoRequest(1L, TipoBatida.ENTRADA, ontem8h, null, null)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("inativo");
    }

    @Test
    void rn03_naoPermiteBatidaNoFuturo() {
        LocalDateTime amanha = LocalDateTime.now().plusDays(1);
        assertThatThrownBy(() -> service.registrar(new RegistroPontoRequest(1L, TipoBatida.ENTRADA, amanha, null, null)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("futuro");
    }

    @Test
    void rn04_primeiraBatidaPrecisaSerEntrada() {
        batidasExistentes();
        assertThatThrownBy(() -> service.registrar(new RegistroPontoRequest(1L, TipoBatida.SAIDA, ontem8h, null, null)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("ENTRADA");
    }

    @Test
    void rn05_bloqueiaBatidaDuplicada() {
        batidasExistentes(batida(TipoBatida.ENTRADA, ontem8h));
        assertThatThrownBy(() -> service.registrar(
                new RegistroPontoRequest(1L, TipoBatida.SAIDA, ontem8h.plusMinutes(1), null, null)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("duplicada");
        verify(registroRepository, never()).save(any());
    }

    @Test
    void rn06_intervaloCurtoGeraOcorrencia() {
        batidasExistentes(batida(TipoBatida.ENTRADA, ontem8h),
                batida(TipoBatida.SAIDA_INTERVALO, ontem8h.plusHours(4)));
        when(registroRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RegistroPontoResponse resp = service.registrar(new RegistroPontoRequest(
                1L, TipoBatida.RETORNO_INTERVALO, ontem8h.plusHours(4).plusMinutes(30), null, null));

        assertThat(resp.status()).isEqualTo(StatusRegistro.SUSPEITO);
        verify(ocorrenciaRepository).save(any(Ocorrencia.class));
    }

    @Test
    void rn10_ajusteManualExigeJustificativa() {
        assertThatThrownBy(() -> service.registrar(
                new RegistroPontoRequest(1L, TipoBatida.ENTRADA, ontem8h, OrigemBatida.AJUSTE_MANUAL, " ")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("justificativa");
    }
}
