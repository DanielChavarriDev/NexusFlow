
package com.nexusflow.iam.application.port.in;

import com.nexusflow.iam.domain.model.Permission;

import java.util.List;

public interface GetAllPermissionsUseCase {

    List<Permission> execute();
}