package petcare.model;

/**
 * Erro causado por violação de uma regra de negócio (RN01 a RN07) ou por dado inválido.
 * A mensagem é escrita para ser exibida diretamente ao usuário.
 * O campo opcional indica qual campo da tela deve receber o foco.
 */
public class RegraDeNegocioException extends RuntimeException {

    private final String campo;

    public RegraDeNegocioException(String mensagem) {
        this(mensagem, null);
    }

    public RegraDeNegocioException(String mensagem, String campo) {
        super(mensagem);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
