
package com.nexusflow.iam.interfaces.dto.response;

import com.nexusflow.iam.domain.model.Permission;

import java.util.UUID;

public record PermissionResponse(
        UUID id,
        String code,
        String description) {

    public static PermissionResponse fromDomain(Permission permission) {
        return new PermissionResponse(
                permission.getId(),
                permission.getCode(),
                permission.getDescription());
    }
}