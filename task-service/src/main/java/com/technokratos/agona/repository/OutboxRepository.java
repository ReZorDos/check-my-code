package com.technokratos.agona.repository;

import com.technokratos.agona.model.OutboxTaskEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class OutboxRepository {

    private static final String FIND_UNSENT =
            "SELECT * FROM outbox_task WHERE sent = false ORDER BY created_at ASC";
    private static final String INSERT =
            "INSERT INTO outbox_task (id, created_at, updated_at, task_id, deadline, review_deadline, max_score, sent) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE outbox_task SET updated_at = ?, task_id = ?, deadline = ?, review_deadline = ?, max_score = ?, sent = ? WHERE id = ?";

    private static final RowMapper<OutboxTaskEvent> ROW_MAPPER = new OutboxTaskEventRowMapper();

    private final JdbcTemplate jdbcTemplate;

    public OutboxTaskEvent save(OutboxTaskEvent event) {
        LocalDateTime now = LocalDateTime.now();
        if (event.getId() == null) {
            UUID id = UUID.randomUUID();
            event.setId(id);
            event.setCreatedAt(now);
            event.setUpdatedAt(now);
            jdbcTemplate.update(INSERT,
                    id, now, now, event.getTaskId(), event.getDeadline(), event.getReviewDeadline(),
                    event.getMaxScore(), event.isSent()
            );
        } else {
            event.setUpdatedAt(now);
            jdbcTemplate.update(UPDATE,
                    now, event.getTaskId(), event.getDeadline(), event.getReviewDeadline(),
                    event.getMaxScore(), event.isSent(), event.getId()
            );
        }
        return event;
    }

    public List<OutboxTaskEvent> findBySentFalseOrderByCreatedAtAsc() {
        return jdbcTemplate.query(FIND_UNSENT, ROW_MAPPER);
    }

    private static class OutboxTaskEventRowMapper implements RowMapper<OutboxTaskEvent> {
        @Override
        public OutboxTaskEvent mapRow(ResultSet rs, int rowNum) throws SQLException {
            Timestamp updatedAt = rs.getTimestamp("updated_at");
            Timestamp deadline = rs.getTimestamp("deadline");
            Timestamp reviewDeadline = rs.getTimestamp("review_deadline");
            return OutboxTaskEvent.builder()
                    .id(rs.getObject("id", UUID.class))
                    .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
                    .updatedAt(updatedAt != null ? updatedAt.toLocalDateTime() : null)
                    .taskId(rs.getObject("task_id", UUID.class))
                    .deadline(deadline != null ? deadline.toLocalDateTime() : null)
                    .reviewDeadline(reviewDeadline != null ? reviewDeadline.toLocalDateTime() : null)
                    .maxScore(rs.getObject("max_score", Integer.class))
                    .sent(rs.getBoolean("sent"))
                    .build();
        }
    }
}
