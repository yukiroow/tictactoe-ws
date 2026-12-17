package com.svi.controller;

import javax.ws.rs.NotFoundException;
import java.util.UUID;

final class UuidPath {
    private UuidPath() {
    }

    static UUID parse(String value) {
        try {
            UUID id = UUID.fromString(value);
            if (id.toString().equalsIgnoreCase(value)) {
                return id;
            }
        } catch (IllegalArgumentException e) {
            throw new NotFoundException(e);
        }
        throw new NotFoundException();
    }
}
