package com.svi.dto.response;

import com.svi.dto.common.ApiResponse;

import java.util.List;

public class AllPlayersResponse extends ApiResponse<List<PlayerResponse>> {
    public AllPlayersResponse() {
    }

    public AllPlayersResponse(List<PlayerResponse> data, String message) {
        super(data, message);
    }
}
