
package com.nexusflow.iam.application.port.in;

import com.nexusflow.iam.domain.model.Role;

import java.util.List;

public interface GetAllRolesUseCase {

    List<Role> execute();
}