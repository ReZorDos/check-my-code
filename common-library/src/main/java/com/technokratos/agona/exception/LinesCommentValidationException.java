package com.technokratos.agona.exception;

public class LinesCommentValidationException extends ValidationException {
    public LinesCommentValidationException(int countLines) {
        super(String.format("File have only %s lines", countLines));
    }
}
