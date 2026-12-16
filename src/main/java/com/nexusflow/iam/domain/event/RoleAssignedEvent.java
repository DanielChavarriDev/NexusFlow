
package com.nexusflow.iam.domain.event;

import java.time.Instant;
import java.util.UUID;

public record RoleAssignedEvent(
        UUID membershipId,
        UUID roleId,
        Instant occurredOn) implements IamDomainEvent {
}