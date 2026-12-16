
package com.nexusflow.iam.domain.event;

import java.time.Instant;
import java.util.UUID;

public record MembershipActivatedEvent(
        UUID membershipId,
        UUID userId,
        UUID companyId,
        Instant occurredOn) implements IamDomainEvent {
}