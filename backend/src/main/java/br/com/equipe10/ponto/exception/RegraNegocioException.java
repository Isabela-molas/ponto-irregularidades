package br.com.equipe10.ponto.exception;

/** Lançada quando uma regra de negócio é quebrada. Vira HTTP 422. */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
