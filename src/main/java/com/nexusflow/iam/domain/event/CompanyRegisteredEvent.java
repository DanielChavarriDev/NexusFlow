
package com.nexusflow.iam.domain.event;

import java.time.Instant;
import java.util.UUID;

public record CompanyRegisteredEvent(
        UUID companyId,
        String businessName,
        Instant occurredOn) implements IamDomainEvent {
}