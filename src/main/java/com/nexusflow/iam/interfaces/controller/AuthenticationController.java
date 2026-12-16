
package com.nexusflow.iam.interfaces.controller;

import com.nexusflow.iam.application.port.in.AuthenticateUserUseCase;
import com.nexusflow.iam.interfaces.dto.request.AuthenticationRequest;
import com.nexusflow.iam.interfaces.dto.response.AuthenticationResponse;
import com.nexusflow.iam.interfaces.dto.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/iam/auth")
@Tag(name = "Authentication", description = "Endpoints for user authentication and access management")
public class AuthenticationController {

    private final AuthenticateUserUseCase authenticateUserUseCase;

    public AuthenticationController(
            AuthenticateUserUseCase authenticateUserUseCase) {
        this.authenticateUserUseCase = authenticateUserUseCase;
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user", description = """
            Authenticates a user using their email, password and company ID.
            Returns a JWT access token when authentication is successful.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User authenticated successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthenticationResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data or validation failure", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Invalid email or password", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "User does not have an active membership in the selected company", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<AuthenticationResponse> authenticate(
            @Valid @RequestBody AuthenticationRequest request) {

        var command = new AuthenticateUserUseCase.Command(
                request.email(),
                request.password(),
                request.companyId());

        var result = authenticateUserUseCase.execute(command);

        var response = new AuthenticationResponse(
                result.userId(),
                result.companyId(),
                result.accessToken(),
                result.tokenType(),
                result.expiresIn());

        return ResponseEntity.ok(response);
    }
}