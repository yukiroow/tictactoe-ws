package com.svi.dto.response;

import com.svi.dto.common.ApiResponse;

import java.util.List;

public class PlayerGamesResponse extends ApiResponse<List<PlayerGameResponse>> {
    public PlayerGamesResponse() {
    }

    public PlayerGamesResponse(List<PlayerGameResponse> data, String message) {
        super(data, message);
    }
}
