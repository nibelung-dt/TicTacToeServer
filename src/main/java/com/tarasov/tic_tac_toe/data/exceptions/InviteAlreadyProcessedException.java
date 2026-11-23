package com.tarasov.tic_tac_toe.data.exceptions;

public class InviteAlreadyProcessedException extends RuntimeException {
    public InviteAlreadyProcessedException(String message) {
        super(message);
    }
}