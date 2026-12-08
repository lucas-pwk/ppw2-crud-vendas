package br.edu.vendas.util.exception;

/**
 * Erro de regra de negócio. A mensagem é mostrada ao usuário como está,
 * por isso deve ser escrita em linguagem amigável.
 */
public class ErroSistemaException extends Exception {

    private static final long serialVersionUID = 1L;

    public ErroSistemaException(String message) {
        super(message);
    }

    public ErroSistemaException(String message, Throwable cause) {
        super(message, cause);
    }
}
