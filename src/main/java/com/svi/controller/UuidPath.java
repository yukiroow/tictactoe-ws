package com.svi.controller;

import javax.ws.rs.NotFoundException;
import java.util.UUID;

final class UuidPath {
    private UuidPath() {
    }

    static UUID parse(String value) {
        try {
            UUID id = UUID.fromString(value);
            // UUID.fromString also accepts shortened groups such as 1-1-1-1-1.
            if (id.toString().equalsIgnoreCase(value)) {
                return id;
            }
        } catch (IllegalArgumentException e) {
            throw new NotFoundException(e);
        }
        throw new NotFoundException();
    }
}
