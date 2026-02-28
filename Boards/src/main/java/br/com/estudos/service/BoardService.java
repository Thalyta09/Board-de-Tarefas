package br.com.estudos.service;

import br.com.estudos.persistence.dao.BoardColumnDAO;
import br.com.estudos.persistence.dao.BoardDAO;
import br.com.estudos.persistence.entity.BoardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;

@AllArgsConstructor
public class BoardService {
    private final Connection connection;

    public BoardEntity insert(final BoardEntity entity) throws SQLException {
        var dao = new BoardDAO(connection);
        var boardColumnDAO = new BoardColumnDAO(connection);

        try {
            dao.insert(entity);
            var columns = entity.getBoardColumns().stream().map(
                    c -> { c.setBoard(entity);
                    return c;
                    }).toList();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }

        return entity;
    }

    public boolean delete(final Long id) throws SQLException {
        var dao = new BoardDAO(connection);

        try {
            if (!dao.exists(id)) {
                return false;
            }

            dao.delete(id);
            return true;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }
}