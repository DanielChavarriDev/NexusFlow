
package com.nexusflow.iam.application.exception;

public class RoleAssignmentNotAllowedException extends RuntimeException {

    public RoleAssignmentNotAllowedException(String message) {
        super(message);
    }
}