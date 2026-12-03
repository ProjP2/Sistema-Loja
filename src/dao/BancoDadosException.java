package dao;

import java.sql.SQLException;

public class BancoDadosException extends RuntimeException {

    public BancoDadosException(String acao, SQLException causa) {
        super("Não foi possível " + acao + ". " + causa.getMessage(), causa);
    }
}
