package starsoverme.domain.map.entity;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum MapVisibility {
    PUBLIC, FOLLOWER, PRIVATE;

    @JsonCreator
    public static MapVisibility fromValue(String value) {
        return valueOf(value);
    }
}
