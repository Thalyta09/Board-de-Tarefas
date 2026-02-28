package br.com.estudos;

import br.com.estudos.persistence.migration.MigrationStrategy;
import br.com.estudos.ui.MainMenu;

import java.sql.SQLException;

import static br.com.estudos.persistence.config.ConnectionConfig.getConnection;

public class Main {
    public static void main(String[] args) throws SQLException {
        try (var connection = getConnection()) {
            new MigrationStrategy(connection).executeMigration();
        }
        new MainMenu().execute();
    }
}