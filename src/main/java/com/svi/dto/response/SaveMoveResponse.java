package com.svi.dto.response;

public class SaveMoveResponse {
    private String message;

    public SaveMoveResponse() {
    }

    public SaveMoveResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
