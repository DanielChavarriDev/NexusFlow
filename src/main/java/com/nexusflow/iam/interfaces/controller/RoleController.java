
package com.nexusflow.iam.interfaces.controller;

import com.nexusflow.iam.application.port.in.GetAllRolesUseCase;
import com.nexusflow.iam.application.port.in.GetRoleByIdUseCase;
import com.nexusflow.iam.interfaces.dto.response.RoleResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/iam/roles")
@Tag(name = "Role Management", description = "Consultation of available system roles")
public class RoleController {

    private final GetAllRolesUseCase getAllRolesUseCase;
    private final GetRoleByIdUseCase getRoleByIdUseCase;

    public RoleController(
            GetAllRolesUseCase getAllRolesUseCase,
            GetRoleByIdUseCase getRoleByIdUseCase) {
        this.getAllRolesUseCase = getAllRolesUseCase;
        this.getRoleByIdUseCase = getRoleByIdUseCase;
    }

    @GetMapping
    @Operation(summary = "Get all roles")
    public ResponseEntity<List<RoleResponse>> getAllRoles() {

        List<RoleResponse> roles = getAllRolesUseCase.execute()
                .stream()
                .map(RoleResponse::fromDomain)
                .toList();

        return ResponseEntity.ok(roles);
    }

    @GetMapping("/{roleId}")
    @Operation(summary = "Get role by ID")
    public ResponseEntity<RoleResponse> getRoleById(
            @PathVariable UUID roleId) {

        var role = getRoleByIdUseCase.execute(roleId);

        return ResponseEntity.ok(RoleResponse.fromDomain(role));
    }
}