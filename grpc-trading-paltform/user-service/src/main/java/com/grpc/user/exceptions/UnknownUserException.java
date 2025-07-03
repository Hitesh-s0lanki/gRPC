package com.grpc.user.exceptions;

public class UnknownUserException extends RuntimeException {

    private static final String MESSAGE = "USER [id=%d] is not found";

    public UnknownUserException(Integer userId) {
        super(MESSAGE.formatted(userId));
    }

}
