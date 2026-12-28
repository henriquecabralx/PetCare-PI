package petcare.dao;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fabrica de conexões JDBC com o MySQL. Os dados de acesso (URL, usuário e senha) vêm do arquivo
 * petcare.properties, procurado na pasta em que o programa é executado (no NetBeans, a pasta do projeto).
 * Se o arquivo não existir, usa MySQL local, usuário root e senha vazia.
 */
public final class Conexao {

    private static final String ARQUIVO = "petcare.properties";
    private static final String URL_PADRAO = "jdbc:mysql://localhost:3306/petcare"
            + "?useSSL=false&allowPublicKeyRetrieval=true&useUnicode=true&characterEncoding=UTF-8";

    private static Properties config;

    private Conexao() { }

    private static synchronized Properties config() {
        if (config == null) {
            Properties p = new Properties();
            p.setProperty("db.url", URL_PADRAO);
            p.setProperty("db.usuario", "root");
            p.setProperty("db.senha", "");
            Path arquivo = Paths.get(ARQUIVO);
            if (Files.isReadable(arquivo)) {
                try (InputStream in = new FileInputStream(arquivo.toFile())) {
                    p.load(new java.io.InputStreamReader(in, StandardCharsets.UTF_8));
                } catch (IOException e) {
                    throw new ErroDeBancoDeDados("Não foi possível ler o arquivo " + ARQUIVO + ".", e);
                }
            }
            config = p;
        }
        return config;
    }

    /** Abre uma nova conexão. Quem chama deve fechá-la (try-with-resources). */
    public static Connection obter() throws SQLException {
        Properties p = config();
        return DriverManager.getConnection(p.getProperty("db.url"), p.getProperty("db.usuario"), p.getProperty("db.senha"));
    }

    /** Verifica se é possível conectar. Lança ErroDeBancoDeDados com explicação se não for. */
    public static void testar() {
        try (Connection c = obter()) {
            c.isValid(3);
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    public static String getUrl() {
        return config().getProperty("db.url");
    }
}
