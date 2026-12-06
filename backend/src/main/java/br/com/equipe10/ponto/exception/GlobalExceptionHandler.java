package br.com.equipe10.ponto.exception;

import br.com.equipe10.ponto.dto.ErroResponse;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Transforma exceções em respostas JSON claras (requisito 3 do projeto). */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponse> regraNegocio(RegraNegocioException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErroResponse(422, e.getMessage()));
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> naoEncontrado(RecursoNaoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErroResponse(404, e.getMessage()));
    }

    /** Erros de @Valid nos DTOs: lista todos os campos inválidos. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException e) {
        List<String> detalhes = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .toList();
        return ResponseEntity.badRequest()
                .body(new ErroResponse(400, "Dados inválidos", detalhes, LocalDateTime.now()));
    }

    /** JSON mal formatado ou valor de enum inexistente (ex.: tipo "ALMOCO"). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> jsonInvalido(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest()
                .body(new ErroResponse(400, "Corpo da requisição inválido. Confira o formato do JSON e os valores permitidos."));
    }

    /** Parâmetro de URL faltando ou com tipo errado (ex.: ?data=ontem em vez de 2026-12-05). */
    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErroResponse> parametroInvalido(Exception e) {
        return ResponseEntity.badRequest()
                .body(new ErroResponse(400, "Parâmetro ausente ou inválido: " + e.getMessage()));
    }

    /** Falha ao falar com o Groq (chave errada/ausente, limite de uso, fora do ar). */
    @ExceptionHandler({NonTransientAiException.class, TransientAiException.class})
    public ResponseEntity<ErroResponse> assistenteIndisponivel(RuntimeException e) {
        log.warn("Falha na chamada ao modelo de IA: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErroResponse(503, "A assistente está indisponível no momento. "
                        + "Verifique a variável GROQ_API_KEY ou tente novamente em instantes."));
    }

    /** Rota inexistente. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResponse> rotaInexistente(NoResourceFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErroResponse(404, "Endpoint não encontrado: /" + e.getResourcePath()));
    }

    /** Qualquer outro erro: loga o detalhe e devolve mensagem amigável. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> generico(Exception e) {
        log.error("Erro inesperado", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErroResponse(500, "Ocorreu um erro interno. Tente novamente ou contate o suporte."));
    }
}
