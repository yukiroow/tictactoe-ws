package com.svi.dto.response;

import com.svi.dto.common.ApiResponse;
import com.svi.dto.item.GameItem;

import java.util.List;

public class GamesResponse extends ApiResponse<List<GameItem>> {
    public GamesResponse() {
    }

    public GamesResponse(List<GameItem> list, String msg, int page, int total) {
        super(list, msg, page, total);
    }
}
