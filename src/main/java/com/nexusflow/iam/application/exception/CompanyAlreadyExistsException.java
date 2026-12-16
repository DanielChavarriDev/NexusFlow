package com.nexusflow.iam.application.exception;

public class CompanyAlreadyExistsException extends RuntimeException {

    public CompanyAlreadyExistsException() {
        super("A company with this tax identifier already exists");
    }
}