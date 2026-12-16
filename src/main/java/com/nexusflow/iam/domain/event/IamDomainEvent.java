
package com.nexusflow.iam.domain.event;

import java.time.Instant;

public interface IamDomainEvent {

    Instant occurredOn();
}