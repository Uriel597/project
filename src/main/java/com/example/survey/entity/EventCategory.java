package com.example.survey.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum EventCategory {
    EVENT("event"),
    HOLIDAY("holiday"),
    TEST("test");

    private final String code;

    EventCategory(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static EventCategory fromCode(String value) {
        if (value == null) {
            return null;
        }
        for (EventCategory category : values()) {
            if (category.code.equalsIgnoreCase(value)) {
                return category;
            }
        }
        throw new IllegalArgumentException("不正なカテゴリーです: " + value);
    }
}