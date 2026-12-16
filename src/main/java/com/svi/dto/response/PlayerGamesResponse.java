package com.svi.dto.response;

import com.svi.dto.common.ApiResponse;
import com.svi.dto.item.PlayerGameItem;

import java.util.List;

public class PlayerGamesResponse extends ApiResponse<List<PlayerGameItem>> {
    public PlayerGamesResponse() {
    }

    public PlayerGamesResponse(List<PlayerGameItem> list, String msg, int page, int total) {
        super(list, msg, page, total);
    }
}
