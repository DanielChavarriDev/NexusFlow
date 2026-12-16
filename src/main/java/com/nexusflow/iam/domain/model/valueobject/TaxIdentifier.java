
package com.nexusflow.iam.domain.model.valueobject;

import java.util.Objects;

public record TaxIdentifier(String value) {

    public TaxIdentifier {
        Objects.requireNonNull(value, "Tax identifier cannot be null");

        value = value.trim();

        if (!value.matches("\\d{11}")) {
            throw new IllegalArgumentException(
                    "Tax identifier must contain exactly 11 digits");
        }
    }
}