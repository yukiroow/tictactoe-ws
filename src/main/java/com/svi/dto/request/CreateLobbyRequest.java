package com.svi.dto.request;

import javax.json.bind.annotation.JsonbProperty;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

public class CreateLobbyRequest extends ResolveLobbyRequest {
    public static final String CODE_PATTERN = "[^,\\r\\n/]+";

    @NotBlank
    @Pattern(regexp = CODE_PATTERN)
    private String lobbyCode;

    @JsonbProperty("lobbycode")
    public String getLobbyCode() {
        return lobbyCode;
    }

    @JsonbProperty("lobbycode")
    public void setLobbyCode(String lobbyCode) {
        this.lobbyCode = lobbyCode;
    }
}
