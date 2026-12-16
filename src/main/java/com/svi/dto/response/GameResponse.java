package com.svi.dto.response;

import com.svi.dto.common.ApiResponse;
import com.svi.dto.item.MoveItem;

import java.util.List;

public class GameResponse extends ApiResponse<List<MoveItem>> {
    public GameResponse() {
    }

    public GameResponse(List<MoveItem> list, String msg, int page, int total) {
        super(list, msg, page, total);
    }
}
