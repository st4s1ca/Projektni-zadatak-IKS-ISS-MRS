package com.cuisinecruise.backend.model;

import java.util.List;

public enum JedinicaMere {
    GRAM, KILOGRAM, MILILITAR, LITAR, KOMAD;

    public List<JedinicaMere> dozvoljeneJedinice() {
        return switch (this) {
            case GRAM, KILOGRAM -> List.of(GRAM, KILOGRAM);
            case MILILITAR, LITAR -> List.of(MILILITAR, LITAR);
            case KOMAD -> List.of(KOMAD);
        };
    }
}
