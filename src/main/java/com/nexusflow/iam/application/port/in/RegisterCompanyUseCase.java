
package com.nexusflow.iam.application.port.in;

import com.nexusflow.iam.domain.model.Company;

public interface RegisterCompanyUseCase {

    Company execute(Command command);

    record Command(
            String businessName,
            String taxIdentifier) {
    }
}