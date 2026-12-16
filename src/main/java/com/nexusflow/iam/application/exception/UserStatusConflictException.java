
package com.nexusflow.iam.application.exception;

public class UserStatusConflictException extends RuntimeException {

    public UserStatusConflictException(String message) {
        super(message);
    }
}