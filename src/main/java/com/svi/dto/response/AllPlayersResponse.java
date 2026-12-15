package com.svi.dto.response;

import com.svi.dto.common.ApiResponse;
import com.svi.dto.item.PlayerItem;

import java.util.List;

public class AllPlayersResponse extends ApiResponse<List<PlayerItem>> {
    public AllPlayersResponse() {
    }

    public AllPlayersResponse(List<PlayerItem> data, String message) {
        super(data, message);
    }
}
