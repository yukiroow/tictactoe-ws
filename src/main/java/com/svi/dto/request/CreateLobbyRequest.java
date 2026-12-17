package com.svi.dto.request;

import com.svi.constant.ValidationPattern;

import javax.json.bind.annotation.JsonbProperty;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

public class CreateLobbyRequest extends ResolveLobbyRequest {
    @NotBlank
    @Pattern(regexp = ValidationPattern.LOBBY_CODE)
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
