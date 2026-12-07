package com.jfcbxp.supervendedor.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.redisson.codec.TypedJsonJacksonCodec;

public final class RedissonCodecFactory {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    private RedissonCodecFactory() {
    }

    public static TypedJsonJacksonCodec forMap(Class<?> keyType, Class<?> valueType) {
        return new TypedJsonJacksonCodec(keyType, valueType, OBJECT_MAPPER);
    }
}
