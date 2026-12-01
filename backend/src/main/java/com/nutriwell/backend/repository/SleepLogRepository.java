package com.nutriwell.backend.repository;

import com.nutriwell.backend.model.SleepLog;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public class SleepLogRepository {
    private final JdbcTemplate jdbcTemplate;

    public SleepLogRepository(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }

    public SleepLog save(int userId, Double hours, String quality, LocalDate date) {
        var keys = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            var statement = connection.prepareStatement("INSERT INTO SleepLogs "
                    + "(user_id, hours_slept, sleep_quality, logged_date) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setInt(1, userId); statement.setDouble(2, hours); statement.setString(3, quality);
            statement.setDate(4, Date.valueOf(date)); return statement;
        }, keys);
        Number key = keys.getKey();
        if (key == null) throw new DataRetrievalFailureException("MySQL did not return a generated sleep log ID.");
        return new SleepLog(key.intValue(), userId, hours, quality, date);
    }

    public Optional<SleepLog> findByUserIdAndDate(int userId, LocalDate date) {
        return jdbcTemplate.query("SELECT sleep_log_id, user_id, hours_slept, sleep_quality, logged_date "
                + "FROM SleepLogs WHERE user_id = ? AND logged_date = ?", (rs, rowNum) -> new SleepLog(
                rs.getInt("sleep_log_id"), rs.getInt("user_id"), rs.getDouble("hours_slept"),
                rs.getString("sleep_quality"), rs.getDate("logged_date").toLocalDate()), userId, Date.valueOf(date))
                .stream().findFirst();
    }

    public boolean update(int id, int userId, Double hours, String quality, LocalDate date) {
        return jdbcTemplate.update("UPDATE SleepLogs SET hours_slept = ?, sleep_quality = ?, logged_date = ? "
                + "WHERE sleep_log_id = ? AND user_id = ?", hours, quality, Date.valueOf(date), id, userId) > 0;
    }

    public boolean delete(int id, int userId) {
        return jdbcTemplate.update("DELETE FROM SleepLogs WHERE sleep_log_id = ? AND user_id = ?", id, userId) > 0;
    }
}
