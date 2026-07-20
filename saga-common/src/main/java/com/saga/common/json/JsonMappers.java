package com.saga.common.json;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public final class JsonMappers {

    public static ObjectMapper create() {
        return new ObjectMapper().registerModule(new JavaTimeModule());
    }

    private JsonMappers() {
    }
}
