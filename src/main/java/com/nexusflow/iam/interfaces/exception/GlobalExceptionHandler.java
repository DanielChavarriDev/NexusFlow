
package com.nexusflow.iam.interfaces.exception;

import com.nexusflow.iam.application.exception.InactiveMembershipException;
import com.nexusflow.iam.application.exception.InvalidCredentialsException;
import com.nexusflow.iam.application.exception.PermissionNotFoundException;
import com.nexusflow.iam.application.exception.RoleAlreadyExistsException;
import com.nexusflow.iam.interfaces.dto.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.nexusflow.iam.application.exception.UserAlreadyExistsException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import com.nexusflow.iam.application.exception.RoleAssignmentNotAllowedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import com.nexusflow.iam.application.exception.CompanyAlreadyExistsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import com.nexusflow.iam.application.exception.RoleNotFoundException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.nexusflow.iam.application.exception.UserProfileAccessDeniedException;
import com.nexusflow.iam.application.service.UserNotFoundException;
import com.nexusflow.iam.application.exception.UserStatusConflictException;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

        private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

        @ExceptionHandler(InvalidCredentialsException.class)
        public ResponseEntity<ErrorResponse> handleInvalidCredentials(
                        InvalidCredentialsException exception,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.UNAUTHORIZED,
                                exception.getMessage(),
                                request.getRequestURI(),
                                Map.of());
        }

        @ExceptionHandler(InactiveMembershipException.class)
        public ResponseEntity<ErrorResponse> handleInactiveMembership(
                        InactiveMembershipException exception,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.FORBIDDEN,
                                exception.getMessage(),
                                request.getRequestURI(),
                                Map.of());
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleValidation(
                        MethodArgumentNotValidException exception,
                        HttpServletRequest request) {

                Map<String, String> details = exception.getBindingResult()
                                .getFieldErrors()
                                .stream()
                                .collect(Collectors.toMap(
                                                error -> error.getField(),
                                                error -> error.getDefaultMessage() != null
                                                                ? error.getDefaultMessage()
                                                                : "Invalid value",
                                                (first, second) -> first));

                return buildResponse(
                                HttpStatus.BAD_REQUEST,
                                "Request validation failed",
                                request.getRequestURI(),
                                details);
        }

        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ErrorResponse> handleInvalidRequestBody(
                        HttpMessageNotReadableException exception,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.BAD_REQUEST,
                                "Request body is invalid or contains an incorrect data format",
                                request.getRequestURI(),
                                Map.of());
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleUnexpectedException(
                        Exception exception,
                        HttpServletRequest request) {

                log.error("Unexpected error processing request: {}",
                                request.getRequestURI(), exception);

                return buildResponse(
                                HttpStatus.INTERNAL_SERVER_ERROR,
                                "An unexpected internal error occurred",
                                request.getRequestURI(),
                                Map.of());
        }

        @ExceptionHandler(CompanyAlreadyExistsException.class)
        public ResponseEntity<ErrorResponse> handleCompanyAlreadyExists(
                        CompanyAlreadyExistsException exception,
                        HttpServletRequest request) {

                ErrorResponse error = new ErrorResponse(
                                Instant.now(),
                                HttpStatus.CONFLICT.value(),
                                HttpStatus.CONFLICT.getReasonPhrase(),
                                exception.getMessage(),
                                request.getRequestURI(),
                                Map.of());

                return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }

        @ExceptionHandler(UserAlreadyExistsException.class)
        public ResponseEntity<ErrorResponse> handleUserAlreadyExists(
                        UserAlreadyExistsException exception,
                        HttpServletRequest request) {

                ErrorResponse error = new ErrorResponse(
                                Instant.now(),
                                HttpStatus.CONFLICT.value(),
                                HttpStatus.CONFLICT.getReasonPhrase(),
                                exception.getMessage(),
                                request.getRequestURI(),
                                Map.of());

                return ResponseEntity
                                .status(HttpStatus.CONFLICT)
                                .body(error);
        }

        private ResponseEntity<ErrorResponse> buildResponse(
                        HttpStatus status,
                        String message,
                        String path,
                        Map<String, String> details) {

                ErrorResponse response = new ErrorResponse(
                                Instant.now(),
                                status.value(),
                                status.getReasonPhrase(),
                                message,
                                path,
                                details);

                return ResponseEntity.status(status).body(response);
        }

        @ExceptionHandler(UserProfileAccessDeniedException.class)
        public ResponseEntity<ErrorResponse> handleUserProfileAccessDenied(
                        UserProfileAccessDeniedException exception,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.FORBIDDEN,
                                exception.getMessage(),
                                request.getRequestURI(),
                                Map.of());
        }

        @ExceptionHandler(UserNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleUserNotFound(
                        UserNotFoundException exception,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.NOT_FOUND,
                                exception.getMessage(),
                                request.getRequestURI(),
                                Map.of());
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ErrorResponse> handleIllegalArgument(
                        IllegalArgumentException exception,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.BAD_REQUEST,
                                exception.getMessage(),
                                request.getRequestURI(),
                                Map.of());
        }

        @ExceptionHandler(UserStatusConflictException.class)
        public ResponseEntity<ErrorResponse> handleUserStatusConflict(
                        UserStatusConflictException exception,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.CONFLICT,
                                exception.getMessage(),
                                request.getRequestURI(),
                                Map.of());
        }

        @ExceptionHandler(RoleAssignmentNotAllowedException.class)
        public ResponseEntity<ErrorResponse> handleRoleAssignmentNotAllowed(
                        RoleAssignmentNotAllowedException exception,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.FORBIDDEN,
                                exception.getMessage(),
                                request.getRequestURI(),
                                Map.of());
        }

        @ExceptionHandler(RoleNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleRoleNotFound(
                        RoleNotFoundException exception,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.NOT_FOUND,
                                exception.getMessage(),
                                request.getRequestURI(),
                                Map.of());
        }


@ExceptionHandler(RoleAlreadyExistsException.class)
public ResponseEntity<ErrorResponse> handleRoleAlreadyExists(
        RoleAlreadyExistsException exception,
        HttpServletRequest request
) {
    return buildResponse(
            HttpStatus.CONFLICT,
            exception.getMessage(),
            request.getRequestURI(),
            Map.of()
    );
}

@ExceptionHandler(PermissionNotFoundException.class)
public ResponseEntity<ErrorResponse> handlePermissionNotFound(
        PermissionNotFoundException exception,
        HttpServletRequest request
) {
    return buildResponse(
            HttpStatus.NOT_FOUND,
            exception.getMessage(),
            request.getRequestURI(),
            Map.of()
    );
}
}