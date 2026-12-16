
package com.nexusflow.iam.interfaces.dto.response;

import com.nexusflow.iam.domain.model.Role;

import java.util.Set;
import java.util.UUID;

public record RoleResponse(
        UUID id,
        String name,
        String description,
        Set<UUID> permissionIds) {

    public static RoleResponse fromDomain(Role role) {
        return new RoleResponse(
                role.getId(),
                role.getName(),
                role.getDescription(),
                role.getPermissionIds());
    }
}