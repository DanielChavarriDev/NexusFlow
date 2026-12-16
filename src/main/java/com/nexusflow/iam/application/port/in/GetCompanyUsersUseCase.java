
package com.nexusflow.iam.application.port.in;

import com.nexusflow.iam.domain.model.User;

import java.util.List;

public interface GetCompanyUsersUseCase {

    List<User> execute();
}