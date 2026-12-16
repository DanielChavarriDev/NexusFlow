
package com.nexusflow.iam.application.exception;

public class UserProfileAccessDeniedException extends RuntimeException {

    public UserProfileAccessDeniedException() {
        super("You are not allowed to update another user's profile");
    }
}