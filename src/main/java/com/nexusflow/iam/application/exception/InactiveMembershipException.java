
package com.nexusflow.iam.application.exception;

public class InactiveMembershipException extends RuntimeException {

    public InactiveMembershipException() {
        super("User does not have an active membership in this company");
    }
}