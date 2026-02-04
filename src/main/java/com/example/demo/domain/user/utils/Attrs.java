package com.example.demo.domain.user.utils;

import java.util.Map;

public class Attrs {
    private Attrs() {}

    @SuppressWarnings("unchecked")
    public static Map<String, Object> asMap(Object v) {
        if (v == null) return null;
        if (v instanceof Map<?, ?> m) return (Map<String, Object>) m;
        return null; // 또는 throw new IllegalStateException(...)
    }

    public static String asString(Object v) {
        return v == null ? null : v.toString();
    }
}
