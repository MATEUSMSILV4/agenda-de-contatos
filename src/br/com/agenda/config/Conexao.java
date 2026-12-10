package br.com.agenda.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Abre conexões com o PostgreSQL.
 *
 *  
 */
public final class Conexao {

    private static final String ARQUIVO_CONFIG = "config.properties";

    private Conexao() {
    }

    
    public static Connection getConexao() throws SQLException {
        Properties config = carregarArquivo();

        String url = obter("DB_URL", config, "db.url");
        String usuario = obter("DB_USER", config, "db.user");
        String senha = obter("DB_PASSWORD", config, "db.password");

        if (url == null || usuario == null || senha == null) {
            throw new SQLException("Erro na conexão com o banco de dados  "
                     + ARQUIVO_CONFIG + ".");
        }
        return DriverManager.getConnection(url, usuario, senha);
    }

    private static Properties carregarArquivo() {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(ARQUIVO_CONFIG)) {
            props.load(in);
        } catch (IOException e) {
            
        }
        return props;
    }

    private static String obter(String variavelAmbiente, Properties props, String chave) {
        String valor = System.getenv(variavelAmbiente);
        if (valor == null || valor.isBlank()) {
            valor = props.getProperty(chave);
        }
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
