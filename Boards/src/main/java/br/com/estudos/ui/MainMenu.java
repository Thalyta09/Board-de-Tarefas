package br.com.estudos.ui;

import br.com.estudos.persistence.entity.BoardColumnEntity;
import br.com.estudos.persistence.entity.BoardColumnKindEnum;
import br.com.estudos.persistence.entity.BoardEntity;
import br.com.estudos.service.BoardQueryService;
import br.com.estudos.service.BoardService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static br.com.estudos.persistence.config.ConnectionConfig.getConnection;
import static br.com.estudos.persistence.entity.BoardColumnKindEnum.*;

public class MainMenu {
    private final Scanner scanner = new Scanner(System.in).useDelimiter("\n");

    public void execute() throws SQLException {
        System.out.println("Bem vindo ao gerenciador de boards, escolha a opção do menu desejada.");
        var optional = -1;

        while (true) {
            System.out.println("1 - Criar um novo board.");
            System.out.println("2 - Selecionar um board.");
            System.out.println("3 - Deletar um board.");
            System.out.println("4 - Sair.");
            optional = scanner.nextInt();

            switch (optional) {
                case 1 -> createBoard();
                case 2 -> selectBoard();
                case 3 -> deleteBoard();
                case 4 -> System.exit(0);
                default -> System.out.println("Opção inválida, informe uma opção válida do menu.");
            }
        }
    }

    private void createBoard() throws SQLException {
        List<BoardColumnEntity> columns = new ArrayList<>();
        var entity = new BoardEntity();

        System.out.println("Informe um nome do seu board.");
        entity.setName(scanner.next());

        System.out.println("Seu board terá colunas além das três padrões? Se sim informe quantas, se não digite '0'");
        var adcColumns = scanner.nextInt();

        System.out.println("Informe o nome da coluna inicial do seu board.");
        var initalColumnName = scanner.next();
        var initialColumn = createColumn(initalColumnName, INITIAL, 0);
        columns.add(initialColumn);

        for (int i = 0; i < adcColumns; i++) {
            System.out.println("Informe o nome da coluna de pendências do seu board.");
            var pendingColumnName = scanner.next();
            var pendingColumn = createColumn(pendingColumnName, PENDING, i + 1);
            columns.add(pendingColumn);
        }

        System.out.println("Informe o nome da coluna final do seu board.");
        var finalColumnName = scanner.next();
        var finalColumn = createColumn(finalColumnName, FINAL, adcColumns + 1);
        columns.add(finalColumn);

        System.out.println("Informe o nome da coluna de cancelados do seu board.");
        var cancelColumnName = scanner.next();
        var cancelColumn = createColumn(cancelColumnName, CANCEL, adcColumns + 2);
        columns.add(cancelColumn);

        entity.setBoardColumns(columns);
        try (var connection = getConnection()) {
            var service = new BoardService(connection);
            service.insert(entity);
        }
    }

    private void selectBoard() throws SQLException {
        System.out.println("Informe o id do board que deseja selecionar.");
        var id = scanner.nextLong();

        try (var connection = getConnection()) {
            var queryService = new BoardQueryService(connection);
            var optional = queryService.finalById(id);
            optional.ifPresentOrElse(b -> new BoardMenu(b).execute(),
                    () -> System.out.printf("Não foi encontrado um board com id %s.\n", id));
        }
    }

    private void deleteBoard() throws SQLException {
        System.out.println("Informe o id do board que você deseja excluir.");
        var id = scanner.nextLong();

        try (var connection = getConnection()) {
            var service = new BoardService(connection);

            if (service.delete(id))
                System.out.printf("O board %s foi deletado.\n", id);
            else
                System.out.printf("Não foi localizado um board com id %s.\n", id);
        }
    }

    private BoardColumnEntity createColumn(final String name, final BoardColumnKindEnum kind, final int order) {
        var boardColumn = new BoardColumnEntity();
        boardColumn.setName(name);
        boardColumn.setKind(kind);
        boardColumn.setOrder(order);
        return boardColumn;
    }

}