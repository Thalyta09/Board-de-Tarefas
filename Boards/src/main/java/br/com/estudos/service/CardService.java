package br.com.estudos.service;

import br.com.estudos.dto.BoardColumnInfoDTO;
import br.com.estudos.exception.CardBlockedException;
import br.com.estudos.exception.CardFinishedException;
import br.com.estudos.exception.EntityNotFoundException;
import br.com.estudos.persistence.dao.BlockDAO;
import br.com.estudos.persistence.dao.CardDAO;
import br.com.estudos.persistence.entity.CardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static br.com.estudos.persistence.entity.BoardColumnKindEnum.CANCEL;
import static br.com.estudos.persistence.entity.BoardColumnKindEnum.FINAL;

@AllArgsConstructor
public class CardService {
    private final Connection connection;

    public CardEntity create(final CardEntity entity) throws SQLException {
        try {
            var dao = new CardDAO(connection);
            dao.insert(entity);
            connection.commit();
            return entity;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }

    public void moveToNextColumn(final Long cardId, final List<BoardColumnInfoDTO> boardColumnInfo) throws SQLException {
        try {
            var dao = new CardDAO(connection);
            var optional = dao.findById(cardId);
            var dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card de id %s não foi encontrado.".formatted(cardId))
            );

            if (dto.blocked()) {
                var message = "O card %s está bloqueado, é necessário desbloquea-lo para mover.".formatted(cardId);
                throw new CardBlockedException(message);
            }

            var currentColumn = boardColumnInfo.stream()
                    .filter(bc -> bc.id().equals(dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card informado pertence a outro board."));

            if (currentColumn.kind().equals(FINAL)) {
                throw new CardFinishedException("O card já está finalizado.");
            }

            var nextColumn = boardColumnInfo.stream()
                    .filter(bc -> bc.order() == currentColumn.order() + 1)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card está cancelado"));

            dao.moveToColumn(nextColumn.id(), cardId);
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }

    public void cancel(final Long cardId, final Long cancelColumnId,
                       final List<BoardColumnInfoDTO> boardColumnInfo) throws SQLException {
        try {
            var dao = new CardDAO(connection);
            var optional = dao.findById(cardId);
            var dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card de id %s não foi encontrado.".formatted(cardId))
            );

            if (dto.blocked()) {
                var message = "O card %s está bloqueado, é necessário desbloquea-lo para mover.".formatted(cardId);
                throw new CardBlockedException(message);
            }

            var currentColumn = boardColumnInfo.stream()
                    .filter(bc -> bc.id().equals(dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card informado pertence a outro board."));

            if (currentColumn.kind().equals(FINAL)) {
                throw new CardFinishedException("O card já está finalizado.");
            }

            boardColumnInfo.stream()
                    .filter(bc -> bc.order() == currentColumn.order() + 1)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card está cancelado."));

            dao.moveToColumn(cancelColumnId, cardId);
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }

    public void block (final Long id, final String reason,
                       final List<BoardColumnInfoDTO> boardColumnInfo) throws SQLException {
        try {
            var dao = new CardDAO(connection);
            var optional = dao.findById(id);
            var dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card de id %s não foi encontrado.".formatted(id))
            );

            if (dto.blocked()) {
                var message = "O card %s já se encontra bloqueado.".formatted(id);
                throw new CardBlockedException(message);
            }

            var currentColumn = boardColumnInfo.stream()
                    .filter(bc -> bc.id().equals(dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card informado pertence a outro board."));

            if (currentColumn.kind().equals(FINAL) || currentColumn.kind().equals(CANCEL)) {
                throw new IllegalStateException("O card está na coluna do tipo %s e não pode ser bloqueado.".formatted(currentColumn.kind()));
            }

            var blockDAO = new BlockDAO(connection);
            blockDAO.block(reason, id);
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }

    public void unblock(final Long id, final String reason) throws SQLException {
        try {
            var dao = new CardDAO(connection);
            var optional = dao.findById(id);
            var dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card de id %s não foi encontrado.".formatted(id))
            );

            if (!dto.blocked()) {
                var message = "O card %s não está bloqueado.".formatted(id);
                throw new CardBlockedException(message);
            }

            var blockDAO = new BlockDAO(connection);
            blockDAO.unblock(reason, id);
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }

}