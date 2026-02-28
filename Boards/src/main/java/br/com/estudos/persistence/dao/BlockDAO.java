package br.com.estudos.persistence.dao;

import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.OffsetDateTime;

import static br.com.estudos.persistence.converter.OffsetDateTimeConverter.ofTimestamp;

@AllArgsConstructor
public class BlockDAO {
    private final Connection connection;

    public void block(final String reason, final Long idCard) throws SQLException {
        var sql = "INSERT INTO BLOCKS (blocked_at, block_reason, card_id) VALUES (?,?,?);";
        try (var statement = connection.prepareStatement(sql)) {
            var i = 1;
            statement.setTimestamp(i++, ofTimestamp(OffsetDateTime.now()));
            statement.setString(i++, reason);
            statement.setLong(i, idCard);
            statement.executeUpdate();
        }
    }

    public void unblock(final String reason, final Long idCard) throws SQLException {
        var sql = "UPDATE BLOCKS SET unblocked_at = ?, unblock_reason = ? WHERE card_id = ? AND unblock_reason IS NULL;";
        try (var statement = connection.prepareStatement(sql)) {
            var i = 1;
            statement.setTimestamp(i++, ofTimestamp(OffsetDateTime.now()));
            statement.setString(i++, reason);
            statement.setLong(i, idCard);
            statement.executeUpdate();
        }
    }
}