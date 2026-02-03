package com.banking.ledger.application.metadata;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class Metadata {

    private final Map<String, Object> values;

    private Metadata(final Map<String, Object> values) {
        this.values = Objects.requireNonNull(values);
    }

    public static Metadata empty() {
        return new Metadata(new HashMap<>());
    }

    public Metadata add(String key, Object value) {
        if (key != null && value != null) {
            values.put(key, value);
        }
        return this;
    }

    public Map<String, Object> getValues() {
        return new HashMap<>(values);
    }
}
