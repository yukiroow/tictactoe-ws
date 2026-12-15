package com.svi.dto.response;

import com.svi.dto.common.ApiResponse;

import java.util.List;

public class GameResponse extends ApiResponse<List<MoveResponse>> {
    public GameResponse() {
    }

    public GameResponse(List<MoveResponse> data, String message) {
        super(data, message);
    }
}
