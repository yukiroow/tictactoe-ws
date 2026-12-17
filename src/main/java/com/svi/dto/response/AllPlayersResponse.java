package com.svi.dto.response;

import com.svi.dto.common.ApiResponse;
import com.svi.dto.item.PlayerListItem;

import java.util.List;

public class AllPlayersResponse extends ApiResponse<List<PlayerListItem>> {
    public AllPlayersResponse() {
    }

    public AllPlayersResponse(List<PlayerListItem> list, String msg, int page, int total) {
        super(list, msg, page, total);
    }
}
