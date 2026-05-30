package com.technokratos.agona.repository;

import com.technokratos.agona.model.Task;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class TaskRepository {

    private static final String FIND_BY_ID =
            "SELECT * FROM task WHERE id = ? AND deleted = false";
    private static final String FIND_ALL =
            "SELECT * FROM task WHERE deleted = false";
    private static final String FIND_EXPIRED =
            "SELECT * FROM task WHERE deadline <= ? AND processed = false AND deleted = false";
    private static final String INSERT =
            "INSERT INTO task (id, created_at, updated_at, title, description, starter_code, deadline, review_deadline, max_score, processed, deleted) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE task SET updated_at = ?, title = ?, description = ?, starter_code = ?, deadline = ?, review_deadline = ?, max_score = ?, processed = ? WHERE id = ? AND deleted = false";
    private static final String SOFT_DELETE =
            "UPDATE task SET deleted = true, updated_at = ? WHERE id = ?";

    private static final RowMapper<Task> ROW_MAPPER = new TaskRowMapper();

    private final JdbcTemplate jdbcTemplate;

    public Optional<Task> findById(UUID id) {
        List<Task> tasks = jdbcTemplate.query(FIND_BY_ID, ROW_MAPPER, id);
        return tasks.stream().findFirst();
    }

    public List<Task> findAll() {
        return jdbcTemplate.query(FIND_ALL, ROW_MAPPER);
    }

    public List<Task> findAllPaginated(LocalDateTime deadlineFrom, LocalDateTime deadlineTo, int page, int size) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = buildFilterSql("SELECT * FROM task", deadlineFrom, deadlineTo, params);
        sql.append(" ORDER BY created_at DESC LIMIT ? OFFSET ?");
        params.add(size);
        params.add((long) page * size);
        return jdbcTemplate.query(sql.toString(), ROW_MAPPER, params.toArray());
    }

    public long count(LocalDateTime deadlineFrom, LocalDateTime deadlineTo) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = buildFilterSql("SELECT COUNT(*) FROM task", deadlineFrom, deadlineTo, params);
        Long count = jdbcTemplate.queryForObject(sql.toString(), Long.class, params.toArray());
        return count != null ? count : 0;
    }

    public Task save(Task task) {
        LocalDateTime now = LocalDateTime.now();
        if (task.getId() == null) {
            UUID id = UUID.randomUUID();
            task.setId(id);
            task.setCreatedAt(now);
            task.setUpdatedAt(now);
            jdbcTemplate.update(INSERT,
                    id, now, now, task.getTitle(), task.getDescription(), task.getStarterCode(),
                    task.getDeadline(), task.getReviewDeadline(), task.getMaxScore(), task.isProcessed(), false
            );
        } else {
            task.setUpdatedAt(now);
            jdbcTemplate.update(UPDATE,
                    now, task.getTitle(), task.getDescription(), task.getStarterCode(),
                    task.getDeadline(), task.getReviewDeadline(), task.getMaxScore(), task.isProcessed(), task.getId()
            );
        }
        return task;
    }

    public void softDelete(Task task) {
        jdbcTemplate.update(SOFT_DELETE, LocalDateTime.now(), task.getId());
    }

    public List<Task> findExpiredTasks(LocalDateTime now) {
        return jdbcTemplate.query(FIND_EXPIRED, ROW_MAPPER, now);
    }

    public List<Task> findAllExcluding(List<UUID> taskIds) {
        if (taskIds.isEmpty()) {
            return findAll();
        }
        String placeholders = taskIds.stream().map(id -> "?").collect(Collectors.joining(", "));
        String sql = "SELECT * FROM task WHERE id NOT IN (" + placeholders + ") AND deleted = false";
        return jdbcTemplate.query(sql, ROW_MAPPER, taskIds.toArray());
    }

    private StringBuilder buildFilterSql(String base, LocalDateTime deadlineFrom, LocalDateTime deadlineTo, List<Object> params) {
        StringBuilder sql = new StringBuilder(base).append(" WHERE deleted = false");
        if (deadlineFrom != null) {
            sql.append(" AND deadline >= ?");
            params.add(deadlineFrom);
        }
        if (deadlineTo != null) {
            sql.append(" AND deadline <= ?");
            params.add(deadlineTo);
        }
        return sql;
    }

    private static class TaskRowMapper implements RowMapper<Task> {
        @Override
        public Task mapRow(ResultSet rs, int rowNum) throws SQLException {
            Timestamp updatedAt = rs.getTimestamp("updated_at");
            Timestamp deadline = rs.getTimestamp("deadline");
            Timestamp reviewDeadline = rs.getTimestamp("review_deadline");
            return Task.builder()
                    .id(rs.getObject("id", UUID.class))
                    .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
                    .updatedAt(updatedAt != null ? updatedAt.toLocalDateTime() : null)
                    .title(rs.getString("title"))
                    .description(rs.getString("description"))
                    .starterCode(rs.getString("starter_code"))
                    .deadline(deadline != null ? deadline.toLocalDateTime() : null)
                    .reviewDeadline(reviewDeadline != null ? reviewDeadline.toLocalDateTime() : null)
                    .maxScore(rs.getObject("max_score", Integer.class))
                    .processed(rs.getBoolean("processed"))
                    .deleted(rs.getBoolean("deleted"))
                    .build();
        }
    }
}
