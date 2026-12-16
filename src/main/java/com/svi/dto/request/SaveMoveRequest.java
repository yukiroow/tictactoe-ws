package com.svi.dto.request;

import com.svi.constant.DateTimeFormat;

import javax.json.bind.annotation.JsonbProperty;
import javax.json.bind.annotation.JsonbTransient;
import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class SaveMoveRequest {
    private static final String UUID_PATTERN =
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";

    @NotNull
    @Pattern(regexp = UUID_PATTERN)
    private String gameId;

    @NotNull
    @Pattern(regexp = UUID_PATTERN)
    private String playerId;

    @NotBlank
    @Pattern(regexp = "[^,\\r\\n]+", message = "playername must not contain commas or line breaks")
    private String playerName;

    @NotNull
    @Pattern(regexp = "[XO]")
    private String symbol;

    @NotNull
    @Min(0)
    @Max(8)
    private Integer location;

    @NotNull
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}")
    private String dateSave;

    public SaveMoveRequest() {
    }

    @JsonbProperty("gameid")
    public String getGameId() {
        return gameId;
    }

    @JsonbProperty("gameid")
    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    @JsonbProperty("playerid")
    public String getPlayerId() {
        return playerId;
    }

    @JsonbProperty("playerid")
    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    @JsonbProperty("playername")
    public String getPlayerName() {
        return playerName;
    }

    @JsonbProperty("playername")
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public Integer getLocation() {
        return location;
    }

    public void setLocation(Integer location) {
        this.location = location;
    }

    @JsonbProperty("datesave")
    public String getDateSave() {
        return dateSave;
    }

    @JsonbProperty("datesave")
    public void setDateSave(String dateSave) {
        this.dateSave = dateSave;
    }

    @AssertTrue(message = "datesave must be a valid calendar date and time")
    @JsonbTransient
    public boolean isDateSaveValid() {
        if (dateSave == null) {
            return true;
        }
        try {
            LocalDateTime parsed = LocalDateTime.parse(dateSave, DateTimeFormat.RECORD_FORMATTER);
            return DateTimeFormat.RECORD_FORMATTER.format(parsed).equals(dateSave);
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
