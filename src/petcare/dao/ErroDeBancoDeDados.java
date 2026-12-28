package petcare.dao;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import petcare.model.RegraDeNegocioException;

/**
 * Falha ao acessar o banco de dados. A mensagem é escrita para o usuário e, por isso, esta
 * exceção é exibida pelas telas do mesmo modo que as demais mensagens de regra de negócio.
 * O erro técnico original é registrado no log.
 */
public class ErroDeBancoDeDados extends RegraDeNegocioException {

    private static final Logger LOG = Logger.getLogger("petcare.dao");

    public ErroDeBancoDeDados(String mensagem, Throwable causa) {
        super(mensagem);
        initCause(causa);
    }

    /** Converte uma SQLException em uma mensagem compreensível. */
    public static ErroDeBancoDeDados de(SQLException e) {
        LOG.log(Level.SEVERE, "Erro de banco de dados", e);
        String estado = e.getSQLState() == null ? "" : e.getSQLState();
        String texto = e.getMessage() == null ? "" : e.getMessage();
        String minusculo = texto.toLowerCase();
        String mensagem;
        if (minusculo.contains("no suitable driver")) {
            mensagem = "O driver JDBC do MySQL não foi encontrado. Adicione ao projeto a biblioteca \"MySQL JDBC Driver\" (mysql-connector-j).";
        } else if (minusculo.contains("access denied") || estado.startsWith("28")) {
            mensagem = "O MySQL recusou o usuário ou a senha. Confira os dados no arquivo petcare.properties.";
        } else if (minusculo.contains("unknown database")) {
            mensagem = "O banco \"petcare\" não existe. Execute os scripts da pasta sql no MySQL Workbench.";
        } else if (estado.equals("42S02") || (minusculo.contains("table") && minusculo.contains("doesn't exist"))) {
            mensagem = "As tabelas do PetCare não foram encontradas. Execute os scripts da pasta sql no MySQL Workbench.";
        } else if (estado.startsWith("08") || minusculo.contains("communications link failure") || minusculo.contains("connection refused")
                || minusculo.contains("could not connect")) {
            mensagem = "Não foi possível conectar ao banco de dados. Verifique se o MySQL está em execução e se o endereço e a porta, "
                    + "no arquivo petcare.properties, estão corretos.";
        } else {
            mensagem = "Erro ao acessar o banco de dados: " + texto;
        }
        return new ErroDeBancoDeDados(mensagem, e);
    }
}
