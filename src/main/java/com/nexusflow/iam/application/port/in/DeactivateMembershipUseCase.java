
package com.nexusflow.iam.application.port.in;

import com.nexusflow.iam.domain.model.Membership;

import java.util.UUID;

public interface DeactivateMembershipUseCase {

    Membership execute(Command command);

    record Command(UUID membershipId) {
    }
}