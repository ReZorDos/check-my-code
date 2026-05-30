package com.technokratos.agona.repository;

import com.technokratos.agona.model.ReviewComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<ReviewComment, UUID> {

    // Задача 1 + существующий endpoint: все комменты assignment + их потомки рекурсивно (1 запрос)
    @Query(value = """
            WITH RECURSIVE comment_tree AS (
                SELECT * FROM review_comment
                WHERE review_assignment_id = :assignmentId
                  AND parent_comment_id IS NULL
                UNION ALL
                SELECT rc.* FROM review_comment rc
                INNER JOIN comment_tree ct ON rc.parent_comment_id = ct.id
            )
            SELECT * FROM comment_tree
            """, nativeQuery = true)
    List<ReviewComment> findAllWithDescendantsByAssignmentId(@Param("assignmentId") UUID assignmentId);

    // Задача 1: один комментарий + все его потомки рекурсивно (1 запрос)
    @Query(value = """
            WITH RECURSIVE comment_tree AS (
                SELECT * FROM review_comment
                WHERE id = :commentId
                UNION ALL
                SELECT rc.* FROM review_comment rc
                INNER JOIN comment_tree ct ON rc.parent_comment_id = ct.id
            )
            SELECT * FROM comment_tree
            """, nativeQuery = true)
    List<ReviewComment> findWithDescendantsById(@Param("commentId") UUID commentId);

    // Задача 3: только корневые комменты без загрузки реплаев
    @Query("SELECT c FROM ReviewComment c WHERE c.reviewAssignment.id = :assignmentId AND c.parentComment IS NULL")
    List<ReviewComment> findRootCommentsFlatByAssignmentId(@Param("assignmentId") UUID assignmentId);
}
