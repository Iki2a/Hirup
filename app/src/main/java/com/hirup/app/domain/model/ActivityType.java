package com.hirup.app.domain.model;

import androidx.annotation.NonNull;

public enum ActivityType {
    JALAN("JALAN", "Jalan", "jalan", "Jalan santai memberi penalti panas paling ringan dibanding aktivitas lain."),
    JOGGING("JOGGING", "Jogging", "lari", "Jogging memberi bobot panas lebih besar dibanding jalan santai."),
    SEPEDA("SEPEDA", "Sepeda", "bersepeda", "Bersepeda sensitif terhadap panas, hujan, dan kualitas udara jalan raya.");

    private final String code;
    private final String displayName;
    private final String verb;
    private final String description;

    ActivityType(String code, String displayName, String verb, String description) {
        this.code = code;
        this.displayName = displayName;
        this.verb = verb;
        this.description = description;
    }

    @NonNull
    public String getCode() {
        return code;
    }

    @NonNull
    public String getDisplayName() {
        return displayName;
    }

    @NonNull
    public String getVerb() {
        return verb;
    }

    @NonNull
    public String getDescription() {
        return description;
    }

    @NonNull
    public static ActivityType fromCode(String code) {
        if (code == null) return JOGGING;
        for (ActivityType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return JOGGING;
    }
}
