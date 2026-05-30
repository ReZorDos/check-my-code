package com.technokratos.agona.exception;

import java.util.UUID;

public class CommentNotFoundException extends NotFoundException {
    public CommentNotFoundException(UUID commentId) {
        super("Comment not found: " + commentId);
    }
}
