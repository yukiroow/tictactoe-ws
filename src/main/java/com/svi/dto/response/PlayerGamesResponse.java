package com.svi.dto.response;

import com.svi.dto.common.ApiResponse;
import com.svi.dto.item.PlayerGameItem;

import java.util.List;

public class PlayerGamesResponse extends ApiResponse<List<PlayerGameItem>> {
    public PlayerGamesResponse() {
    }

    public PlayerGamesResponse(List<PlayerGameItem> data, String message) {
        super(data, message);
    }
}
