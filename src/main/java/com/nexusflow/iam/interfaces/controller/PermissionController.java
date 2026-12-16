
package com.nexusflow.iam.interfaces.controller;

import com.nexusflow.iam.application.port.in.GetAllPermissionsUseCase;
import com.nexusflow.iam.application.port.in.GetPermissionByIdUseCase;
import com.nexusflow.iam.interfaces.dto.response.PermissionResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/iam/permissions")
@Tag(name = "Permission Management", description = "Consultation of available system permissions")
public class PermissionController {

    private final GetAllPermissionsUseCase getAllPermissionsUseCase;
    private final GetPermissionByIdUseCase getPermissionByIdUseCase;

    public PermissionController(
            GetAllPermissionsUseCase getAllPermissionsUseCase,
            GetPermissionByIdUseCase getPermissionByIdUseCase) {
        this.getAllPermissionsUseCase = getAllPermissionsUseCase;
        this.getPermissionByIdUseCase = getPermissionByIdUseCase;
    }

    @GetMapping
    @Operation(summary = "Get all permissions")
    public ResponseEntity<List<PermissionResponse>> getAllPermissions() {

        List<PermissionResponse> permissions = getAllPermissionsUseCase.execute()
                .stream()
                .map(PermissionResponse::fromDomain)
                .toList();

        return ResponseEntity.ok(permissions);
    }

    @GetMapping("/{permissionId}")
    @Operation(summary = "Get permission by ID")
    public ResponseEntity<PermissionResponse> getPermissionById(
            @PathVariable UUID permissionId) {

        var permission = getPermissionByIdUseCase.execute(permissionId);

        return ResponseEntity.ok(
                PermissionResponse.fromDomain(permission));
    }
}