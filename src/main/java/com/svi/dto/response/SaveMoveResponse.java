package com.svi.dto.response;

public class SaveMoveResponse {
    private String msg;

    public SaveMoveResponse() {
    }

    public SaveMoveResponse(String msg) {
        this.msg = msg;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
