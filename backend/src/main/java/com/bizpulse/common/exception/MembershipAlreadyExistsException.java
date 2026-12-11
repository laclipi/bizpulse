package com.bizpulse.common.exception;

public class MembershipAlreadyExistsException extends RuntimeException {

    public MembershipAlreadyExistsException(String message) {
        super(message);
    }
}