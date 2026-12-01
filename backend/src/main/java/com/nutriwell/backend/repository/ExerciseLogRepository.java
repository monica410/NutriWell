package com.nutriwell.backend.repository;

import com.nutriwell.backend.model.ExerciseLog;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

@Repository
public class ExerciseLogRepository {
    private final JdbcTemplate jdbcTemplate;

    public ExerciseLogRepository(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }

    public ExerciseLog save(int userId, String type, Double duration, Double calories, LocalDate date) {
        var keys = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            var statement = connection.prepareStatement("INSERT INTO ExerciseLogs "
                    + "(user_id, exercise_type, duration_minutes, calories_burned, logged_date) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setInt(1, userId); statement.setString(2, type); statement.setDouble(3, duration);
            if (calories == null) statement.setObject(4, null); else statement.setDouble(4, calories);
            statement.setDate(5, Date.valueOf(date));
            return statement;
        }, keys);
        Number key = keys.getKey();
        if (key == null) throw new DataRetrievalFailureException("MySQL did not return a generated exercise log ID.");
        return new ExerciseLog(key.intValue(), userId, type, duration, calories, date);
    }

    public List<ExerciseLog> findByUserIdAndDate(int userId, LocalDate date) {
        return jdbcTemplate.query("SELECT exercise_log_id, user_id, exercise_type, duration_minutes, "
                + "calories_burned, logged_date FROM ExerciseLogs WHERE user_id = ? AND logged_date = "
                + "? ORDER BY exercise_log_id", (rs, rowNum) -> new ExerciseLog(rs.getInt("exercise_log_id"),
                rs.getInt("user_id"), rs.getString("exercise_type"), rs.getDouble("duration_minutes"),
                rs.getObject("calories_burned", Double.class), rs.getDate("logged_date").toLocalDate()),
                userId, Date.valueOf(date));
    }

    public boolean update(int id, int userId, String type, Double duration, Double calories, LocalDate date) {
        return jdbcTemplate.update("UPDATE ExerciseLogs SET exercise_type = ?, duration_minutes = ?, "
                + "calories_burned = ?, logged_date = ? WHERE exercise_log_id = ? AND user_id = ?",
                type, duration, calories, Date.valueOf(date), id, userId) > 0;
    }

    public boolean delete(int id, int userId) {
        return jdbcTemplate.update("DELETE FROM ExerciseLogs WHERE exercise_log_id = ? AND user_id = ?", id, userId) > 0;
    }
}
