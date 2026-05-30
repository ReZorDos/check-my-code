package com.technokratos.agona.exception;

public class FinalScoreMoreThanMaxScoreException extends BadRequestException {
    public FinalScoreMoreThanMaxScoreException(int maxScore, int finalScore) {
        super(String.format("Final score = %s is more than maxScore = %s", finalScore, maxScore));
    }
}
